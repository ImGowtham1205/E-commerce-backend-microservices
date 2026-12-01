package com.example.order_service.service;

import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.order_service.dto.Products;
import com.example.order_service.dto.UpdateStockRequest;
import com.example.order_service.exception.ProductStockUpdationException;
import com.example.order_service.feign.ProductMicroService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProductMicroServiceCall {
	
	private final ProductMicroService productService;
	private final CacheManager cacheManager;
	
	@Retry(name = "productService", fallbackMethod = "fetchProductByIdFallBack")
	@CircuitBreaker(name = "productService")
	public Products fetchProductById(long id) {
		log.info("Request sent to product service to fetch product details for productId: {}", id);
		return productService.fetchProductById(id);
	}
	
	@CircuitBreaker(name = "productService", fallbackMethod = "updateStockFallBack")
	public void updateStock(UpdateStockRequest stockRequest) {
		log.info("Request sent to Product Service to update stock for product with ID: {}", stockRequest.getProductId());
		 ResponseEntity<String> response = productService.updateStock(stockRequest);
		 
		 if(!response.getStatusCode().is2xxSuccessful()) {
			 log.error("Failed to update stock for product with ID: {}",stockRequest.getProductId());
			 throw new ProductStockUpdationException
			 	("Unable To Update Product Stock For ProductID : " + stockRequest.getProductId());
		 }
	}
	
	@Retry(name = "productRedisService", fallbackMethod = "fetchProductByIdRedisFallBack")
	@CircuitBreaker(name = "productRedisService")
	public Products fetchProductByIdFromRedis(long id) {
		Products product = null;
		log.info("productService is down for that reason now request sent to Redis DB to fetch product details for productId: {}", id);
		if(cacheManager.getCache("product-id") != null) {
			product = cacheManager.getCache("product-id").get("product:" + id,Products.class);
			if(product != null)
				return product;
		}
		return product;
	}
	
	@SuppressWarnings("unused")
	private Products fetchProductByIdFallBack(long id, Throwable t) {
		Products product = new Products();
		log.warn("Unable To Fetch Product Information for ProductId: {} from Product Service. Returning empty product. Exception: {}", id, t.getMessage());
		return product;
	}
	
	@SuppressWarnings("unused")
	private void updateStockFallBack(UpdateStockRequest stockRequest, Throwable t) {
		log.warn("Unable to update stock for product with ID: {}. Exception: {}", stockRequest.getProductId(), t.getMessage());
	}
	
	@SuppressWarnings("unused")
	private Products fetchProductByIdRedisFallBack(long id, Throwable t) {
		Products product = new Products();
		log.warn("Unable To Fetch Product Information for ProductId: {} from Redis DB. Returning empty product. Exception: {}", id, t.getMessage());
		return product;
	}
	
}

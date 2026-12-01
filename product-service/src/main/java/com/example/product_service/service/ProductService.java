package com.example.product_service.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.product_service.dto.ProductCleanUpRequest;
import com.example.product_service.dto.ProductView;
import com.example.product_service.dto.UpdateStockRequest;
import com.example.product_service.exception.ProductNotFoundException;
import com.example.product_service.model.Products;
import com.example.product_service.repository.ProductRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepo productRepo;
    private final ProductCleanupService productCleanUpService;
    private final ProductCacheService productCacheService;
     
    public Page<ProductView> fetchProductsByCategory(String category, int page, int size) {
        List<ProductView> content = productCacheService.fetchProductsByCategoryList(category, page, size);
        long total = productCacheService.fetchCategoryCount(category);
        
        log.info("Fetched {} products for category: {}", content.size(), category);
        return new PageImpl<>(content, PageRequest.of(page, size), total);
    }

    public Page<ProductView> fetchAllProducts(int page, int size) {
        List<ProductView> content = productCacheService.fetchAllProductsList(page, size);
        long total = productCacheService.fetchAllCount();
        
        log.info("Fetched {} products in total", content.size());
        return new PageImpl<>(content, PageRequest.of(page, size), total);
    }

    @Cacheable(value = "product-id", key = "'product:' + #id", unless = "#result == null")
    public Products getProductById(long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> {
                	log.error("Product not found with id: {}", id);
					return new ProductNotFoundException("Product not found with id: {}" + id);
				});
    }
    
    @CacheEvict(value = "products", allEntries = true)
    public Products addProduct(Products product) {
    	log.info("Adding product with name and updating cache: {}", product.getProductname());
        return productRepo.save(product);
    }
    
    @Caching(
    			evict = {
    				@CacheEvict(value = "products", allEntries = true)
    			},
    			put = {
    				@CachePut(value = "product-id", key = "'product:' + #product.id")
    			}
    		)
    public Products updateProduct(Products product) {
    	log.info("Adding product with name and updating cache: {}", product.getProductname());
        productRepo.findById(product.getId())
                .orElseThrow(() -> { 
                	log.error("Product not found for update with id: {}", product.getId());
					return new ProductNotFoundException("Product Not Found..");
				});
                
        return productRepo.save(product);
    }

    @Caching(
			evict = {
				@CacheEvict(value = "products", allEntries = true),
				@CacheEvict(value = "product-id", key = "'product:' + #id")
			}
		)
    public Products deleteProduct(long id) {
        Products product = productRepo.findById(id)
        		.orElseThrow(() -> { 
                	log.error("Product not found for deletion with id: {}", id);
					return new ProductNotFoundException("Product Not Found..");
				});
        productCleanUpService.publishProductDeleted(new ProductCleanUpRequest(id));
        productRepo.deleteById(id);
        return product;
    }
    
    @Caching(
			evict = {
				@CacheEvict(value = "products", allEntries = true)
			},
			put = {
				@CachePut(value = "product-id", key = "'product:' + #productId")
			}
		)
public Products updateStock(UpdateStockRequest stockRequest) {
	
    Products product = productRepo.findById(stockRequest.getProductId())
            .orElseThrow(() -> { 
            	log.error("Product not found for update with id: {}", stockRequest.getProductId());
				return new ProductNotFoundException("Product Not Found..");
			});
    
    log.info("Adding product with name and updating cache: {}", product.getProductname());
    product.setStock(stockRequest.getStock());
    return productRepo.save(product);
}
    
}
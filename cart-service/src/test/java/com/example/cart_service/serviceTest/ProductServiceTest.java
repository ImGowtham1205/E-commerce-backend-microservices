package com.example.cart_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.example.cart_service.dto.Products;
import com.example.cart_service.feign.ProductMicroService;
import com.example.cart_service.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
	
	@Mock private ProductMicroService productMicroservice;
    @Mock private CacheManager cacheManager;
    @Mock private Cache cache;
	@InjectMocks private ProductService productService;
    
	@Test
	void fetchProductByIdReturnProductTest() {
		Products product = new Products();
		product.setProductname("Test");
		when(productMicroservice.fetchProductById(anyLong())).thenReturn(product);
		var res = productService.fetchProductById(1);
		assertNotNull(res);
		verify(productMicroservice, times(1)).fetchProductById(anyLong());
	}
	
	@Test
	void fetchProductByIdReturnNullTest() {
		when(productMicroservice.fetchProductById(anyLong())).thenReturn(null);
		var res = productService.fetchProductById(1);
		assertNull(res);
		verify(productMicroservice, times(1)).fetchProductById(anyLong());
	}
	
	@Test
	void fetchProductByIdFromRedisReturnProductTest() {
		long id = 1;
		Products product = new Products();
		product.setProductname("Test");
		when(cacheManager.getCache("product-id")).thenReturn(cache);
		when(cache.get("product:" + id, Products.class)).thenReturn(product);
		var res = productService.fetchProductByIdFromRedis(id);
		assertNotNull(res);
		verify(cacheManager, times(1)).getCache("product-id");
		verify(cache, times(1)).get("product:" + id, Products.class);
	}
	
	@Test
	void fetchProductByIdFromRedisReturnNullTest() {
		long id = 1;
		when(cacheManager.getCache("product-id")).thenReturn(null);
		var res = productService.fetchProductByIdFromRedis(id);
		assertNull(res);
		verify(cacheManager, times(1)).getCache("product-id");
		verify(cache, never()).get("product:" + id, Products.class);
	}
	
	@Test
	void fetchProductByIdFromRedisGetCacheMethodReturnNullTest() {
		long id = 1;
		when(cacheManager.getCache("product-id")).thenReturn(cache);
		when(cache.get("product:" + id, Products.class)).thenReturn(null);
		var res = productService.fetchProductByIdFromRedis(id);
		assertNull(res);
		verify(cacheManager, times(1)).getCache("product-id");
		verify(cache, times(1)).get("product:" + id, Products.class);
	}
	
}

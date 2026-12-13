package com.example.cart_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.cart_service.dto.Products;
import com.example.cart_service.feign.ProductMicroService;
import com.example.cart_service.service.ProductService;

import feign.RetryableException;
import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;

@SpringBootTest(classes = ProductService.class , properties = {
		"resilience4j.retry.instances.productService.max-attempts = 3",
		"resilience4j.retry.instances.productService.wait-duration = 180ms",
		"resilience4j.retry.instances.productRedisService.max-attempts = 3",
		"resilience4j.retry.instances.productRedisService.wait-duration = 100ms"
})

@ImportAutoConfiguration(classes = {
		AopAutoConfiguration.class,
		CircuitBreakerAutoConfiguration.class,
		RetryAutoConfiguration.class
})
class ProductServiceFallbackTest {
	
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private ProductMicroService microService;
	@Autowired private ProductService productService;
	
	@Test
	void fetchProductByIdFallBackTest() {
		long id =  1;
		RetryableException exception = mock(RetryableException.class);
		when(microService.fetchProductById(id)).thenThrow(exception);
		assertNull(productService.fetchProductById(id));
		verify(microService, times(3)).fetchProductById(id);
	}
	
	@Test
	void fetchProductByIdRedisFallBackTest() {
		Cache cache = mock(Cache.class);
		long id =  1;
		when(cacheManager.getCache("product-id")).thenReturn(cache);
		when(cache.get("product:" + id, Products.class))
			.thenThrow(new RedisConnectionFailureException("Redis Connection Failure"));
		assertNull(productService.fetchProductByIdFromRedis(id));
		verify(cacheManager, times(3)).getCache("product-id");
		verify(cache, times(3)).get("product:" + id, Products.class);
	}
	
}

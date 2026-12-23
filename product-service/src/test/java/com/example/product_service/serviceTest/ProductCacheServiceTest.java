package com.example.product_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.product_service.dto.ProductView;
import com.example.product_service.repository.ProductRepo;
import com.example.product_service.service.ProductCacheService;

@ExtendWith(MockitoExtension.class)
class ProductCacheServiceTest {
	
	@Mock private ProductRepo productRepo;
	@InjectMocks private ProductCacheService cacheService;
	
	@Test
	void fetchProductsByCategoryTest() {
		ProductView p = new ProductView(1L, "Test Product", "Test Des", 100L, 10L, "Test");
		List<ProductView> productList = List.of(p);
		Page<ProductView> products = new PageImpl<>(productList, PageRequest.of(0, 1), 1);
		when(productRepo.findByCategory("Test", PageRequest.of(0, 1, Sort.by("id")))).thenReturn(products);
		
		var res = cacheService.fetchProductsByCategoryList("Test", 0, 1);
		verify(productRepo).findByCategory("Test", PageRequest.of(0, 1, Sort.by("id")));
		assertNotNull(res);
		assertEquals(productList, res);
	}
	
	@Test
	void fetchAllProductsTest() {
		ProductView p = new ProductView(1L, "Test Product", "Test Des", 100L, 10L, "Test");
		List<ProductView> productList = List.of(p);
		Page<ProductView> products = new PageImpl<>(productList, PageRequest.of(0, 1), 1);
		when(productRepo.findAllProducts(PageRequest.of(0, 1, Sort.by("id")))).thenReturn(products);
		
		var res = cacheService.fetchAllProductsList(0, 1);
		verify(productRepo).findAllProducts(PageRequest.of(0, 1, Sort.by("id")));
		assertNotNull(res);
		assertEquals(productList, res);
	}
	
	@Test
	void fetchCategoryCountTest() {
		when(productRepo.countByCategory("Test")).thenReturn(5L);
		
		var res = cacheService.fetchCategoryCount("Test");
		verify(productRepo).countByCategory("Test");
		assertEquals(5L, res);
	}
	
	@Test
	void fetchAllCountTest() {
		when(productRepo.count()).thenReturn(500L);
		
		var res = cacheService.fetchAllCount();
		verify(productRepo).count();
		assertEquals(500L, res);
	}
	
}

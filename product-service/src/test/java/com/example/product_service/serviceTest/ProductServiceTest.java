package com.example.product_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.example.product_service.dto.ProductView;
import com.example.product_service.dto.UpdateStockRequest;
import com.example.product_service.exception.ProductNotFoundException;
import com.example.product_service.model.Products;
import com.example.product_service.repository.ProductRepo;
import com.example.product_service.service.ProductCacheService;
import com.example.product_service.service.ProductCleanupService;
import com.example.product_service.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
	
	@Mock private ProductRepo productRepo;
	@Mock private ProductCleanupService productCleanUpService;
	@Mock private ProductCacheService productCacheService;
	@InjectMocks private ProductService productService;
	
	@Test
	void fetchProductsByCategoryTest() {
		ProductView p1 = new ProductView(1L, "Test1", "Test Des1", 100L, 1L, "Test");
		List<ProductView> productList = List.of(p1);
		
		when(productCacheService.fetchProductsByCategoryList("Test", 0, 1)).thenReturn(productList);
		when(productCacheService.fetchCategoryCount("Test")).thenReturn(1L);
		
		var res = productService.fetchProductsByCategory("Test", 0, 1);
		
		verify(productCacheService).fetchProductsByCategoryList("Test", 0, 1);
		verify(productCacheService).fetchCategoryCount("Test");
		assertNotNull(res);
		assertEquals(productList, res.getContent());
		assertEquals(PageRequest.of(0, 1), res.getPageable());
		assertEquals(1L, res.getTotalElements());
	}
	
	@Test
	void fetchAllProductsTest() {
		ProductView p1 = new ProductView(1L, "Test1", "Test Des1", 100L, 1L, "Test");
		List<ProductView> productList = List.of(p1, p1, p1);
		
		when(productCacheService.fetchAllProductsList(0, 3)).thenReturn(productList);
		when(productCacheService.fetchAllCount()).thenReturn(3L);
		
		var res = productService.fetchAllProducts(0, 3);
		
		verify(productCacheService).fetchAllProductsList(0, 3);
		verify(productCacheService).fetchAllCount();
		assertNotNull(res);
		assertEquals(productList, res.getContent());
		assertEquals(PageRequest.of(0, 3), res.getPageable());
		assertEquals(3L, res.getTotalElements());
	}
	
	@Test
	void getByProductByIdReturnsProductTest() {
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		Optional<Products> product = Optional.of(p);
		
		when(productRepo.findById(1L)).thenReturn(product);
		
		var res = productService.getProductById(1L);
		verify(productRepo).findById(1L);
		assertNotNull(res);
		assertEquals(1L, res.getId());
		assertEquals("Test", res.getProductname());
		
	}
	
	@Test
	void getByProductByIdThrowsProductNotFoundExceptionTest() {
		Optional<Products> product = Optional.empty();
		
		when(productRepo.findById(1L)).thenReturn(product);
		
		assertThrows(ProductNotFoundException.class, () -> productService.getProductById(1L));
		verify(productRepo).findById(1L);
		
	}
	
	@Test
	void addProductTest() {
		Products p = new Products();
		when(productRepo.save(p)).thenReturn(p);
		
		productService.addProduct(p);
		verify(productRepo).save(p);
	}
	
	@Test
	void updateProductByIdSuccessTest() {
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		Optional<Products> product = Optional.of(p);
		
		when(productRepo.findById(1L)).thenReturn(product);
		when(productRepo.save(p)).thenReturn(p);
		
		var res = productService.updateProduct(p);
		verify(productRepo).findById(1L);
		verify(productRepo).save(p);
		assertNotNull(res);
		assertEquals(1L, res.getId());
		assertEquals("Test", res.getProductname());
		
	}
	
	@Test
	void updateProductByIdThrowsProductNotFoundExceptionTest() {
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		Optional<Products> product = Optional.empty();
		
		when(productRepo.findById(1L)).thenReturn(product);
		
		assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(p));
		verify(productRepo).findById(1L);
		verify(productRepo, never()).save(p);
	}
	
	@Test
	void deleteProductByIdSuccessTest() {
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		Optional<Products> product = Optional.of(p);
		
		when(productRepo.findById(1L)).thenReturn(product);
		doNothing().when(productRepo).deleteById(1L);
		
		var res = productService.deleteProduct(1L);
		verify(productRepo).findById(1L);
		verify(productRepo).deleteById(1L);
		assertNotNull(res);
		assertEquals(1L, res.getId());
		assertEquals("Test", res.getProductname());
		
	}
	
	@Test
	void deleteProductByIdThrowsProductNotFoundExceptionTest() {
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		Optional<Products> product = Optional.empty();
		
		when(productRepo.findById(1L)).thenReturn(product);
		
		assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(1L));
		verify(productRepo).findById(1L);
		verify(productRepo, never()).deleteById(1L);
	}
	
	@Test
	void updateStockSuccessTest() {
		UpdateStockRequest stockRequest = new UpdateStockRequest(1L, 5L);
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		p.setStock(6L);
		Optional<Products> product = Optional.of(p);
		
		when(productRepo.findById(1L)).thenReturn(product);
		when(productRepo.save(p)).thenReturn(p);
		
		var res = productService.updateStock(stockRequest);
		verify(productRepo).findById(1L);
		verify(productRepo).save(p);
		assertNotNull(res);
		assertEquals(1L, res.getId());
		assertEquals("Test", res.getProductname());
		assertEquals(5L, res.getStock());
		
	}
	
	@Test
	void updateStockThrowsProductNotFoundExceptionTest() {
		UpdateStockRequest stockRequest = new UpdateStockRequest(1L, 5L);
		Products p = new Products();
		p.setId(1L);
		p.setProductname("Test");
		Optional<Products> product = Optional.empty();
		
		when(productRepo.findById(1L)).thenReturn(product);
		
		assertThrows(ProductNotFoundException.class, () -> productService.updateStock(stockRequest));
		verify(productRepo).findById(1L);
		verify(productRepo, never()).save(p);
		
	}
	
}

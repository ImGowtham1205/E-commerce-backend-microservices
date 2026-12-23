package com.example.product_service.controllerTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.product_service.controller.ProductController;
import com.example.product_service.dto.ProductView;
import com.example.product_service.exception.ProductNotFoundException;
import com.example.product_service.filter.JwtFilter;
import com.example.product_service.model.Products;
import com.example.product_service.service.ProductService;

@WebMvcTest(value = ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class PublicApiProductControllerTest {
	
	@MockitoBean private ProductService productService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@Autowired MockMvc mockMvc;
	
	@Test
	void fetchProductByCategoryTest() throws Exception {
		ProductView p1 = new ProductView(1L, "Product 1", "Description 1", 100L, 10L, "Electronics");
		ProductView p2 = new ProductView(2L, "Product 2", "Description 2", 100L, 10L, "Electronics");
		Page<ProductView> productPage = new PageImpl<>(List.of(p1, p2), PageRequest.of(0, 1), 2);
		ResponseEntity<Page<ProductView>> response = ResponseEntity.ok(productPage);
		when(productService.fetchProductsByCategory("Electronics", 0, 1)).thenReturn(productPage);
		
		mockMvc.perform(get("/api/products/Electronics")
				.param("page", "0")
				.param("size", "1"))
				.andExpectAll(
						status().isOk(), 
						jsonPath("$.content[0].productname").value("Product 1"),
						jsonPath("$.content[0].description").value("Description 1"), 
						jsonPath("$.content[0].price").value(100),
						jsonPath("$.content[0].stock").value(10),
						jsonPath("$.content[0].category").value("Electronics"),
						jsonPath("$.content[1].productname").value("Product 2"),
						jsonPath("$.content[1].description").value("Description 2"), 
						jsonPath("$.content[1].price").value(100),
						jsonPath("$.content[1].stock").value(10),
						jsonPath("$.content[1].category").value("Electronics"),
						jsonPath("$.page.totalElements").value(2),
						jsonPath("$.page.totalPages").value(2));
		verify(productService).fetchProductsByCategory("Electronics", 0, 1);
		assertEquals(productPage, response.getBody());
	}
	
	@Test
	void fetchProductByCategoryTestThrowsCategoryNotFoundException() throws Exception {
		when(productService.fetchProductsByCategory("NonExistingCategory", 0, 1))
			.thenReturn(null);
		
		mockMvc.perform(get("/api/products/NonExistingCategory")
				.param("page", "0")
				.param("size", "1"))
				.andExpectAll(
						status().isNotFound(),
						jsonPath("$.message").value("Requested Category Not Available In Database"),
						jsonPath("$.status").value(404),
						jsonPath("$.error").value("Not Found"),
						jsonPath("$.path").value("/api/products/NonExistingCategory"));
		verify(productService).fetchProductsByCategory("NonExistingCategory", 0, 1);
	}
	
	@Test
	void fetchProductByIdTest() throws Exception {
		Products product = new Products();
		product.setId(1L);
		product.setProductname("Product 1");
		product.setDescription("Description 1");
		product.setPrice(100L);
		product.setStock(10L);
		product.setCategory("Electronics");
		
		when(productService.getProductById(1L)).thenReturn(product);
		
		mockMvc.perform(get("/api/products/details/1"))
				.andExpectAll(
						status().isOk(),
						jsonPath("$.productname").value("Product 1"),
						jsonPath("$.id").value(1),
						jsonPath("$.category").value("Electronics"),
						jsonPath("$.description").value("Description 1"),
						jsonPath("$.price").value(100),
						jsonPath("$.stock").value(10));
		verify(productService).getProductById(1L);
	}
	
	@Test
	void fetchProductByIdThrowsProductNotFoundTest() throws Exception {
		when(productService.getProductById(1L)).thenThrow(new ProductNotFoundException("Product not found"));
		
		mockMvc.perform(get("/api/products/details/1"))
		.andExpectAll(
				status().isNotFound(),
				jsonPath("$.message").value("Product not found"),
				jsonPath("$.status").value(404),
				jsonPath("$.error").value("Not Found"),
				jsonPath("$.path").value("/api/products/details/1"));
			
		verify(productService).getProductById(1L);
	}
	
	@Test
	void getProductsTest() throws Exception {
		ProductView p1 = new ProductView(1L, "Product 1", "Description 1", 100L, 10L, "Electronics");
		ProductView p2 = new ProductView(2L, "Product 2", "Description 2", 100L, 10L, "Electronics");
		Page<ProductView> productPage = new PageImpl<>(List.of(p1, p2), PageRequest.of(0, 1), 2);
		ResponseEntity<Page<ProductView>> response = ResponseEntity.ok(productPage);
		when(productService.fetchAllProducts(0, 1)).thenReturn(productPage);
		
		mockMvc.perform(get("/api/products")
				.param("page", "0")
				.param("size", "1"))
				.andExpectAll(
						status().isOk(), 
						jsonPath("$.content[0].productname").value("Product 1"),
						jsonPath("$.content[0].description").value("Description 1"), 
						jsonPath("$.content[0].price").value(100),
						jsonPath("$.content[0].stock").value(10),
						jsonPath("$.content[0].category").value("Electronics"),
						jsonPath("$.content[1].productname").value("Product 2"),
						jsonPath("$.content[1].description").value("Description 2"), 
						jsonPath("$.content[1].price").value(100),
						jsonPath("$.content[1].stock").value(10),
						jsonPath("$.content[1].category").value("Electronics"),
						jsonPath("$.page.totalElements").value(2),
						jsonPath("$.page.totalPages").value(2));
		verify(productService).fetchAllProducts(0, 1);
		assertEquals(productPage, response.getBody());
		
	}
	
	@Test
	void getProductImageTest() throws Exception {
		byte[] imageBytes = "Test Image".getBytes();
		Products product = new Products();
		product.setImagedata(imageBytes);
		product.setImagetype("image/png");
		when(productService.getProductById(1L)).thenReturn(product);
		
		mockMvc.perform(get("/api/products/image/1"))
				.andExpectAll(
						status().isOk(),
						content().contentType("image/png"),
						content().bytes(imageBytes));
		
		verify(productService).getProductById(1L);
		
	}
	
	@Test
	void getProductImageThrowsProductNotFoundExceptionTest() throws Exception {
		when(productService.getProductById(1L)).thenThrow(new ProductNotFoundException("Product not found"));
		
		mockMvc.perform(get("/api/products/image/1"))
		.andExpectAll(
				status().isNotFound(),
				jsonPath("$.message").value("Product not found"),
				jsonPath("$.status").value(404),
				jsonPath("$.error").value("Not Found"),
				jsonPath("$.path").value("/api/products/image/1"));
			
		verify(productService).getProductById(1L);
	}
	
}

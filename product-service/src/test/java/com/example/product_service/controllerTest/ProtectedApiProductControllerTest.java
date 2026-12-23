package com.example.product_service.controllerTest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import com.example.product_service.configuration.SecurityConfig;
import com.example.product_service.controller.ProductController;
import com.example.product_service.dto.UpdateStockRequest;
import com.example.product_service.exception.ProductNotFoundException;
import com.example.product_service.filter.JwtFilter;
import com.example.product_service.model.Products;
import com.example.product_service.service.ProductService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import tools.jackson.databind.ObjectMapper;

@Import(SecurityConfig.class)
@WebMvcTest(value = ProductController.class)
@AutoConfigureMockMvc
class ProtectedApiProductControllerTest {
	
	@MockitoBean private ProductService productService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@Autowired MockMvc mockMvc;
	
	private static ObjectMapper objectMapper;
	private String jsonRequest;
	
	@BeforeAll
	static void setUp() {
		objectMapper = new ObjectMapper();
	}
	
	@BeforeEach
	void filterSetup() throws ServletException, IOException {
		doAnswer(invocation -> {
			FilterChain chain = invocation.getArgument(2);
			chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
			return null;
		}).when(jwtFilter).doFilter(any(), any(), any());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void deleteProductAuthorizedRoleSuccessTest() throws Exception {
		Products product = new Products();
		when(productService.deleteProduct(1L)).thenReturn(product);
		
		mockMvc.perform(delete("/api/admin/deleteproduct/1"))
			.andExpectAll(status().isOk(), content().string("Product Deleted Successfully"));
		verify(productService).deleteProduct(1L);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void deleteProductAuthorizedRoleThrowsProductNotFoundExceptionTest() throws Exception {
		when(productService.deleteProduct(1L)).thenThrow(new ProductNotFoundException("Product Not Found"));
		
		mockMvc.perform(delete("/api/admin/deleteproduct/1"))
			.andExpectAll(status().isNotFound(), jsonPath("$.message").value("Product Not Found"),
					jsonPath("$.status").value(404), jsonPath("$.error").value("Not Found"),
					jsonPath("$.path").value("/api/admin/deleteproduct/1"));
		verify(productService).deleteProduct(1L);
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void deleteProductUnauthorizedRoleSuccessTest() throws Exception {
		
		mockMvc.perform(delete("/api/admin/deleteproduct/1"))
			.andExpect(status().isForbidden());
		verifyNoInteractions(productService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void updateStockAuthorizedRoleSuccessTest() throws Exception {
		UpdateStockRequest stockRequest = new UpdateStockRequest(1L, 10);
		jsonRequest = objectMapper.writeValueAsString(stockRequest);
		Products product = new Products();
		when(productService.updateStock(any(UpdateStockRequest.class))).thenReturn(product);
		
		mockMvc.perform(put("/api/user/updatestock")
					.contentType(MediaType.APPLICATION_JSON)
					.content(jsonRequest))
			.andExpectAll(status().isOk(), 
					content().string("Stock Updated Successfully for Product ID : " + stockRequest.getProductId()));
		verify(productService).updateStock(any(UpdateStockRequest.class));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void updateStockAuthorizedRoleThrowsProductNotFoundExceptionTest() throws Exception {
		UpdateStockRequest stockRequest = new UpdateStockRequest(1L, 10);
		jsonRequest = objectMapper.writeValueAsString(stockRequest);
		when(productService.updateStock(any(UpdateStockRequest.class)))
			.thenThrow(new ProductNotFoundException("Product Not Found"));
		
		mockMvc.perform(put("/api/user/updatestock")
					.contentType(MediaType.APPLICATION_JSON)
					.content(jsonRequest))
					.andExpectAll(status().isNotFound(), jsonPath("$.message").value("Product Not Found"),
								jsonPath("$.status").value(404), jsonPath("$.error").value("Not Found"),
								jsonPath("$.path").value("/api/user/updatestock"));
		verify(productService).updateStock(any(UpdateStockRequest.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void updateStockUnauthorizedRoleTest() throws Exception {
		UpdateStockRequest stockRequest = new UpdateStockRequest(1L, 10);
		jsonRequest = objectMapper.writeValueAsString(stockRequest);
		mockMvc.perform(put("/api/user/updatestock")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
		.andExpect(status().isForbidden());
		
		verifyNoInteractions(productService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void addProductAuthorizedRoleSuccessTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile imagePart = new MockMultipartFile("file", "image.png", "image/png", "Test".getBytes());
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json",jsonRequest.getBytes());;
		when(productService.addProduct(any(Products.class))).thenReturn(product);
		
		mockMvc.perform(multipart("/api/admin/addproduct")
				.file(imagePart)
				.file(prouduct)
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpectAll(status().isOk() , content().string("Product Added Successfully"));
		verify(productService).addProduct(any(Products.class));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void addProductAuthorizedRoleThrowsIOExceptionTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json",jsonRequest.getBytes());
		
		MultipartFile file = mock(MultipartFile.class);

		when(file.getOriginalFilename()).thenReturn("image.png");
		when(file.getContentType()).thenReturn("image/png");
		when(file.getBytes()).thenThrow(new IOException("Failed To Upload Product Image"));
		
		 MockMultipartFile imagePart = new MockMultipartFile("file", "image.png", "image/png", new byte[0]) {
		        @Override
		        public byte[] getBytes() throws IOException {
		            throw new IOException("Failed To Upload Product Image");
		        }
		    };
		 
		mockMvc.perform(multipart("/api/admin/addproduct")
				.file(imagePart)
				.file(prouduct)
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpectAll(status().isInternalServerError(), jsonPath("$.message").value("Failed To Upload Product Image"),
						jsonPath("$.status").value(500), jsonPath("$.error").value("Internal Server Error"),
						jsonPath("$.path").value("/api/admin/addproduct"));
		verify(productService, never()).addProduct(any(Products.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void addProductUnauthorizedRoleTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile imagePart = new MockMultipartFile("file", "image.png", "image/png", "Test".getBytes());
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json", jsonRequest.getBytes());
		
		mockMvc.perform(multipart("/api/admin/addproduct")
				.file(imagePart)
				.file(prouduct)
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpect(status().isForbidden());
		verifyNoInteractions(productService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void updateProductAuthorizedRoleSuccessWithImageTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile imagePart = new MockMultipartFile("file", "image.png", "image/png", "Test".getBytes());
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json", jsonRequest.getBytes());
		when(productService.updateProduct(any(Products.class))).thenReturn(product);
		
		mockMvc.perform(multipart("/api/admin/updateproduct")
				.file(imagePart)
				.file(prouduct)
				.with(req -> {
					req.setMethod("PUT");
					return req;
				})
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpectAll(status().isOk(), content().string("Product Updated Successfully"));
		verify(productService).updateProduct(any(Products.class));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void updateProductAuthorizedRoleSuccessWithImageThrowsIOExceptionTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json", jsonRequest.getBytes());
		MockMultipartFile imagePart = new MockMultipartFile("file", "image.png", "image/png", "Test".getBytes()) {
			@Override
	        public byte[] getBytes() throws IOException {
	            throw new IOException("Failed To Upload Product Image");
	        }
		};
		
		MultipartFile file = mock(MultipartFile.class);
		
		when(file.getOriginalFilename()).thenReturn("image.png");
		when(file.getContentType()).thenReturn("image/png");
		when(file.getBytes()).thenThrow(new IOException("Failed To Upload Product Image"));
		
		mockMvc.perform(multipart("/api/admin/updateproduct")
				.file(imagePart)
				.file(prouduct)
				.with(req -> {
					req.setMethod("PUT");
					return req;
				})
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpectAll(status().isInternalServerError(), 
				jsonPath("$.message").value("Failed To Upload Product Image"),
				jsonPath("$.status").value(500), jsonPath("$.error").value("Internal Server Error"),
				jsonPath("$.path").value("/api/admin/updateproduct"));
		verify(productService, never()).updateProduct(any(Products.class));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void updateProductAuthorizedRoleSuccessWithoutImageTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json", jsonRequest.getBytes());
		when(productService.updateProduct(any(Products.class))).thenReturn(product);
		
		mockMvc.perform(multipart("/api/admin/updateproduct")
				.file(prouduct)
				.with(req -> {
					req.setMethod("PUT");
					return req;
				})
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpectAll(status().isOk(), content().string("Product Updated Successfully"));
		verify(productService).updateProduct(any(Products.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void updateProductUnauthorizedRoleTest() throws Exception {
		Products product = new Products();
		product.setProductname("Test Product");
		jsonRequest = objectMapper.writeValueAsString(product);
		MockMultipartFile imagePart = new MockMultipartFile("file", "image.png", "image/png", "Test".getBytes());
		MockMultipartFile prouduct = new MockMultipartFile("product", "", "application/json", jsonRequest.getBytes());
		
		mockMvc.perform(multipart("/api/admin/updateproduct")
				.file(imagePart)
				.file(prouduct)
				.contentType(MediaType.MULTIPART_FORM_DATA))
				.andExpect(status().isForbidden());
		verifyNoInteractions(productService);
	}
	
}

package com.example.cart_service.controllerTest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cart_service.configuration.SecurityConfig;
import com.example.cart_service.controller.CartController;
import com.example.cart_service.exception.CartItemNotFoundException;
import com.example.cart_service.filter.JwtFilter;
import com.example.cart_service.jwt.JwtService;
import com.example.cart_service.model.Cart;
import com.example.cart_service.service.CartService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = CartController.class)
@Import({SecurityConfig.class})
@AutoConfigureMockMvc
class CartControllerTest {
	
	@MockitoBean private CartService cartService;
	@MockitoBean private JwtService jwtService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter filter;
	@Autowired private MockMvc mockMvc;
	
	private Cart cart;
	private ObjectMapper mapper;
	private String jsonRequest;
	
	@BeforeEach
	void setUp() {
		mapper = new ObjectMapper();
		cart = new Cart();
		cart.setProductId(1);
		cart.setQuantity(1);
	}
	
	@BeforeEach
	void filterSetUp() throws ServletException, IOException {
		doAnswer(inv -> {
			FilterChain chain = inv.getArgument(2);
			chain.doFilter(inv.getArgument(0), inv.getArgument(1));
			return null;
		}).when(filter).doFilter(any(), any(), any());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void addToCartAuthorizedRoleTest() throws Exception {
		jsonRequest = mapper.writeValueAsString(cart);
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn("dummyToken");
		when(jwtService.extractUserId(anyString())).thenReturn(0L);
		when(cartService.addCart(any(Cart.class))).thenReturn(cart);
		
		mockMvc.perform(post("/api/user/addtocart")
					.contentType(MediaType.APPLICATION_JSON)
					.content(jsonRequest))
					.andExpectAll(status().isOk(), content().string("Product Added To Cart Successfully"));
		
		verify(jwtService, times(1)).getToken(any(HttpServletRequest.class));
		verify(jwtService, times(1)).extractUserId(anyString());
		verify(cartService, times(1)).addCart(any(Cart.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void addToCartUnauthorizedRoleTest() throws Exception {
		jsonRequest = mapper.writeValueAsString(cart);
		
		mockMvc.perform(post("/api/user/addtocart")
					.contentType(MediaType.APPLICATION_JSON)
					.content(jsonRequest))
					.andExpect(status().isForbidden());
		verifyNoInteractions(cartService, jwtService);
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void fetchCartItemsAuthorizedRoleTest() throws Exception {
		ResponseEntity<Page<Cart>> userCart;
		Page<Cart> page = new PageImpl<>(List.of(cart), PageRequest.of(0, 10), 1);
	    userCart = ResponseEntity.ok(page);
	    
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn("dummyToken");
		when(jwtService.extractUserId(anyString())).thenReturn(1L);
		when(cartService.fetchCartProduct(anyLong(), anyInt(), anyInt())).thenReturn(userCart);
		
		mockMvc.perform(get("/api/user/getcartitem")
					.param("Page", "0")
					.param("size", "10"))
					.andExpectAll(status().isOk(), jsonPath("$.content[0].productId").value(1),
							jsonPath("$.content[0].quantity").value(1), jsonPath("$.page.totalElements").value(1));
		
		verify(jwtService, times(1)).getToken(any(HttpServletRequest.class));
		verify(jwtService, times(1)).extractUserId(anyString());
		verify(cartService, times(1)).fetchCartProduct(anyLong(), anyInt(), anyInt());
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void fetchCartItemsUnauthorizedRoleTest() throws Exception {
		
		mockMvc.perform(get("/api/user/getcartitem")
				.param("Page", "0")
				.param("size", "10"))
			.andExpect(status().isForbidden());
		verifyNoInteractions(cartService, jwtService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void deleteSelectedCartItemAuthorizedRoleSuccessTest() throws Exception {
		String id = "6b19183b9d5c36f486576319";
		jsonRequest = mapper.writeValueAsString(id);
		when(cartService.findByObjectId(any(ObjectId.class))).thenReturn(cart);
		doNothing().when(cartService).deleteCartItemById(any(Cart.class));
		
		mockMvc.perform(delete("/api/user/deletecartitem")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
		.andExpectAll(status().isOk(), content().string("Product Removed From Your Cart Successfully"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void deleteSelectedCartItemAuthorizedRoleThrowsCartItemNotFoundExceptionTest() throws Exception {
		String id = "6b19183b9d5c36f486576319";
		jsonRequest = mapper.writeValueAsString(id);
		when(cartService.findByObjectId(any(ObjectId.class)))
			.thenThrow(new CartItemNotFoundException("Cart item not found with id: " + id));
		
		mockMvc.perform(delete("/api/user/deletecartitem")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
		.andExpectAll(status().isNotFound(), jsonPath("$.status").value(404), jsonPath("$.error").value("Not Found"), 
				  jsonPath("$.message").value("Cart item not found with id: " + id), 
				  jsonPath("$.path").value("/api/user/deletecartitem"));
		
		verify(cartService, times(1)).findByObjectId(any(ObjectId.class));
		verify(cartService, never()).deleteCartItemById(any(Cart.class));
		
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void deleteSelectedCartItemUnauthorizedRoleTest() throws Exception {
		String id = "6b19183b9d5c36f486576319";
		jsonRequest = mapper.writeValueAsString(id);
		
		mockMvc.perform(delete("/api/user/deletecartitem")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
		.andExpectAll(status().isForbidden());
		
		verifyNoInteractions(cartService);
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void updateCartupdateQuantityAuthorizedRoleTest() throws Exception {
		cart.setId(new ObjectId("6b19183b9d5c36f486576319"));
		
		jsonRequest = mapper.writeValueAsString(cart);
		when(cartService.updateQuantity(any(Cart.class))).thenReturn(cart);
		
		mockMvc.perform(put("/api/user/updatequantity")
					.contentType(MediaType.APPLICATION_JSON)
					.content(jsonRequest))
					.andExpectAll(status().isOk(), content().string("Product Quantity Successfully Updated To Your Cart"));
		
		verify(cartService, times(1)).updateQuantity(any(Cart.class));
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void updateCartupdateQuantityUnauthorizedRoleTest() throws Exception {
		cart.setId(new ObjectId("6b19183b9d5c36f486576319"));
		
		jsonRequest = mapper.writeValueAsString(cart);
		
		mockMvc.perform(put("/api/user/updatequantity")
					.contentType(MediaType.APPLICATION_JSON)
					.content(jsonRequest))
					.andExpect(status().isForbidden());
		
		verifyNoInteractions(cartService);
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void getCartTotalForUserAuthorizedRoleTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn("dummyToken");
		when(jwtService.extractUserId(anyString())).thenReturn(0L);
		when(cartService.getCartTotal(anyLong())).thenReturn(0.0);
		
		mockMvc.perform(get("/api/user/carttotal"))
			.andExpectAll(status().isOk(), content().string("0.0"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void getCartTotalUnauthorizedRoleTest() throws Exception {
		
		mockMvc.perform(get("/api/user/carttotal"))
			.andExpect(status().isForbidden());
		
		verifyNoInteractions(cartService);
	}
	
}

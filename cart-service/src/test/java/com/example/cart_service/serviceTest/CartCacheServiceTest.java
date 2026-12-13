package com.example.cart_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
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

import com.example.cart_service.model.Cart;
import com.example.cart_service.repository.CartRepo;
import com.example.cart_service.service.CartCacheService;

@ExtendWith(MockitoExtension.class)
class CartCacheServiceTest {
	
	@Mock private CartRepo cartRepo;
	@InjectMocks private CartCacheService cacheService;
	
	@Test
	void fetchCartProductListTest() {
		Cart cart = new Cart();
		cart.setProductId(1);
		cart.setQuantity(1);
		cart.setUserId(1);
		
		List<Cart> cartItems = List.of(cart);
		Page<Cart> cartPage = new PageImpl<>(cartItems, PageRequest.of(0, 1), 1);
		
		when(cartRepo.findByUserId(1L, PageRequest.of(0, 1, Sort.by("id").ascending()))).thenReturn(cartPage);
		var res = cacheService.fetchCartProductList(1L, 0, 1);
		assertNotNull(res);
		assertEquals(cartItems, res);
		verify(cartRepo, times(1)).findByUserId(1L, PageRequest.of(0, 1, Sort.by("id").ascending()));
	}
	
	@Test
	void countUserCartTest() {
		when(cartRepo.countByUserId(anyLong())).thenReturn(2L);
		long res = cacheService.countUserCart(1);
		assertEquals(2L, res);
		verify(cartRepo, times(1)).countByUserId(anyLong());
	}
	
}

package com.example.cart_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import com.example.cart_service.dto.Products;
import com.example.cart_service.exception.CartItemNotFoundException;
import com.example.cart_service.model.Cart;
import com.example.cart_service.repository.CartRepo;
import com.example.cart_service.service.CartCacheService;
import com.example.cart_service.service.CartService;
import com.example.cart_service.service.ProductService;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {
	
	@Mock private CartRepo cartRepo;
	@Mock private CartCacheService cartCacheService;
	@Mock private ProductService productService;
	@InjectMocks private CartService cartService;
	
	private Cart cart;
	
	@BeforeEach
	void setUp() {
		cart = new Cart();
		cart.setProductId(1);
		cart.setQuantity(2);
	}
	
	@Test
	void addCartTest() {
		when(cartRepo.save(any(Cart.class))).thenReturn(cart);
		cartService.addCart(cart);
		verify(cartRepo, times(1)).save(any(Cart.class));	
	}
	
	@Test
	void fetchCartProductTest() {
		List<Cart> carts = List.of(cart, cart);
		when(cartCacheService.fetchCartProductList(5L, 1, 2)).thenReturn(carts);
		when(cartCacheService.countUserCart(5L)).thenReturn(5L);

		var response = cartService.fetchCartProduct(5L, 1, 2);
		Page<Cart> body = response.getBody();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(body);
		assertEquals(carts, body.getContent());
		assertEquals(1, body.getNumber());
		assertEquals(2, body.getSize());
		assertEquals(5, body.getTotalElements());
		assertEquals(3, body.getTotalPages());
	}
	
	@Test
	void deleteCartItemByIdTest() {
		doNothing().when(cartRepo).deleteById(any(ObjectId.class));
		ObjectId id = new ObjectId("6b1abedff883ee4aab723e20");
		cart.setId(id);
		cartService.deleteCartItemById(cart);
		
		verify(cartRepo, times(1)).deleteById(any(ObjectId.class));
	}
	
	@Test
	void updateQuantityTest() {
		when(cartRepo.save(any(Cart.class))).thenReturn(cart);
		cartService.updateQuantity(cart);
		verify(cartRepo, times(1)).save(any(Cart.class));
	}
	
	@Test
	void findCartItemByObjectIdSuccessTest() {
		ObjectId id = new ObjectId("6b1abedff883ee4aab723e20");
		when(cartRepo.findById(any(ObjectId.class))).thenReturn(Optional.of(cart));
		
		var cartItem = cartService.findByObjectId(id);
		
		verify(cartRepo, times(1)).findById(any(ObjectId.class));
		assertNotNull(cartItem);
	}
	
	@Test
	void findCartItemByObjectIdThrowsCartItemNotFoundExceptionTest() {
		ObjectId id = new ObjectId("6b1abedff883ee4aab723e20");
		 when(cartRepo.findById(any(ObjectId.class))).thenReturn(Optional.empty());
		
		assertThrows(CartItemNotFoundException.class, () -> cartService.findByObjectId(id));
		
		verify(cartRepo, times(1)).findById(any(ObjectId.class));
	}
	
	@Test
	void deleteUserCartItemsTest() {
		doNothing().when(cartRepo).deleteByUserId(anyLong());
		
		cartService.deleteUserCartItems(1L);
		verify(cartRepo, times(1)).deleteByUserId(anyLong());
	}
	
	@Test
	void deleteCartItemsByProductIdTest() {
		doNothing().when(cartRepo).deleteByProductId(anyLong());
		
		cartService.deleteCartItemsByProductId(1L);
		verify(cartRepo, times(1)).deleteByProductId(anyLong());
	}
	
	@Test
	void getCartTotalFilterConditionMisMatchedTest() {
		cart.setQuantity(0);
	    when(cartRepo.findByUserId(anyLong())).thenReturn(List.of(cart));

	    Double res = cartService.getCartTotal(1);

	    verify(cartRepo, times(1)).findByUserId(anyLong());
	    verify(productService, never()).fetchProductById(anyLong());
	    verify(productService, never()).fetchProductByIdFromRedis(anyLong());
	    assertEquals(0.0, res);
		
	}
	
	@Test
	void getCartTotalFromProductServiceTest() {
		Products product = new Products();
		product.setId(1);
		product.setPrice(100);
		
		when(cartRepo.findByUserId(anyLong())).thenReturn(List.of(cart));
		when(productService.fetchProductById(anyLong())).thenReturn(product);
		
		Double res = cartService.getCartTotal(1);
		verify(cartRepo, times(1)).findByUserId(anyLong());
		verify(productService, times(1)).fetchProductById(anyLong());
		assertEquals(200, res);
	}
	
	@Test
	void getCartTotalFromRedisTest() {
		Products product = new Products();
		product.setId(1);
		product.setPrice(100);
		
		when(cartRepo.findByUserId(anyLong())).thenReturn(List.of(cart));
		when(productService.fetchProductById(anyLong())).thenReturn(null);
		when(productService.fetchProductByIdFromRedis(anyLong())).thenReturn(product);
		
		Double res = cartService.getCartTotal(1);
		verify(cartRepo, times(1)).findByUserId(anyLong());
		verify(productService, times(1)).fetchProductById(anyLong());
		verify(productService, times(1)).fetchProductByIdFromRedis(anyLong());
		assertEquals(200, res);
	}
	
	@Test
	void getCartTotalBothServiceDownReturnZeroPointZeroTest(){
		Products product = new Products();
		product.setId(1);
		product.setPrice(100);
		
		cart.setQuantity(1);
		
		when(cartRepo.findByUserId(anyLong())).thenReturn(List.of(cart));
		when(productService.fetchProductById(anyLong())).thenReturn(null);
		when(productService.fetchProductByIdFromRedis(anyLong())).thenReturn(null);
		
		Double res = cartService.getCartTotal(1);
		verify(cartRepo, times(1)).findByUserId(anyLong());
		verify(productService, times(1)).fetchProductById(anyLong());
		verify(productService, times(1)).fetchProductByIdFromRedis(anyLong());
		assertEquals(0.0, res);
	}
	
}

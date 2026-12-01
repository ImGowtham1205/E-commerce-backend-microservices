package com.example.cart_service.controller;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.cart_service.dto.ProductCleanUpRequest;
import com.example.cart_service.dto.UserCleanUpRequest;
import com.example.cart_service.service.CartService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class CartEventListener {
	
	private final CartService cartService;
	
	@KafkaListener(topics = "user.deleted", groupId = "cart-service-group")
	public void deleteUserCartItems(UserCleanUpRequest req) {
		cartService.deleteUserCartItems(req.getId());
		log.info("User Cart Deleted Records is Successfully For UserId : " + req.getId());
	}
	
	@KafkaListener(topics = "product.deleted", groupId = "cart-service-group")
	public void deleteCartItemsByProductId(ProductCleanUpRequest req) {
		cartService.deleteCartItemsByProductId(req.getProductId());
		log.info("Product Cart Deleted Records is Successfully For All User , "
				+ "Deleted ProductID : " + req.getProductId());
	}
	
}

package com.example.cart_service.controllerTest;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cart_service.controller.CartEventListener;
import com.example.cart_service.dto.ProductCleanUpRequest;
import com.example.cart_service.dto.UserCleanUpRequest;
import com.example.cart_service.service.CartService;

@ExtendWith(MockitoExtension.class)
class CartEventListenerTest {

    @Mock CartService cartService;
    @InjectMocks CartEventListener listener;

    @Test
    void deletesCartItemsOfUser() {
        UserCleanUpRequest req = new UserCleanUpRequest();
        req.setId(1L);

        listener.deleteUserCartItems(req);

        verify(cartService).deleteUserCartItems(1L);
    }

    @Test
    void deletesCartItemsOfProduct() {
        ProductCleanUpRequest req = new ProductCleanUpRequest();
        req.setProductId(10L);

        listener.deleteCartItemsByProductId(req);

        verify(cartService).deleteCartItemsByProductId(10L);
    }
}
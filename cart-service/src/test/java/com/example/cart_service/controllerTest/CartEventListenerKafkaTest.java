package com.example.cart_service.controllerTest;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.cart_service.dto.ProductCleanUpRequest;
import com.example.cart_service.dto.UserCleanUpRequest;
import com.example.cart_service.service.CartService;

@SpringBootTest(properties = {
	    "spring.kafka.bootstrap-servers = ${spring.embedded.kafka.brokers}",
	    "spring.kafka.consumer.auto-offset-reset = earliest",
	    "spring.kafka.producer.value-serializer = org.springframework.kafka.support.serializer.JacksonJsonSerializer",
	    "spring.kafka.producer.properties.spring.json.type.mapping = UserRequest:com.example.cart_service.dto.UserCleanUpRequest,ProductCleanUpRequest:com.example.cart_service.dto.ProductCleanUpRequest",
	    "eureka.client.enabled = false"
	})
@EmbeddedKafka(partitions = 3, topics = {"user.deleted", "product.deleted"})
class CartEventListenerKafkaTest {
	
	@Autowired KafkaTemplate<Long, Object> kafkaTemplate;
    @MockitoBean CartService cartService;
	
    @Test
    void consumesUserDeletedEvent() {
        UserCleanUpRequest req = new UserCleanUpRequest();
        req.setId(1L);
        kafkaTemplate.send("user.deleted", req);
        verify(cartService, timeout(10000)).deleteUserCartItems(1L);
    }
    
    @Test
    void consumesProductDeletedTest() {
    	ProductCleanUpRequest req = new ProductCleanUpRequest();
    	req.setProductId(10L);
    	kafkaTemplate.send("product.deleted", req);
    	verify(cartService, timeout(10000)).deleteCartItemsByProductId(10L);;
    }
    
}

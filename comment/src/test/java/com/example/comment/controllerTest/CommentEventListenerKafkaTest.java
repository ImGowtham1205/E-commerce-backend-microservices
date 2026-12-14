package com.example.comment.controllerTest;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.comment.dto.ProductCleanUpRequest;
import com.example.comment.dto.UserCleanUpRequest;
import com.example.comment.service.CommentService;

@SpringBootTest(properties = {
	    "spring.kafka.bootstrap-servers = ${spring.embedded.kafka.brokers}",
	    "spring.kafka.consumer.auto-offset-reset = earliest",
	    "spring.kafka.producer.value-serializer = org.springframework.kafka.support.serializer.JacksonJsonSerializer",
	    "spring.kafka.producer.properties.spring.json.type.mapping = UserRequest:com.example.comment.dto.UserCleanUpRequest,ProductCleanUpRequest:com.example.comment.dto.ProductCleanUpRequest",
	    "eureka.client.enabled = false"
	})
@EmbeddedKafka(partitions = 3, topics = {"user.deleted", "product.deleted"})
class CommentEventListenerKafkaTest {
	
	@Autowired KafkaTemplate<Long, Object> kafkaTemplate;
	@MockitoBean CommentService commentService;
	
	@Test
	void consumesUserDeletedEvent() {
		UserCleanUpRequest req = new UserCleanUpRequest(1L);
		kafkaTemplate.send("user.deleted", req);
		verify(commentService, timeout(10000)).deleteUserComments(1L);
	}
	
	@Test
	void consumesProductDeletedTest() {
		ProductCleanUpRequest req = new ProductCleanUpRequest(10L);
		kafkaTemplate.send("product.deleted", req);
		verify(commentService, timeout(10000)).deleteproductComments(10L);;
	}
	
}

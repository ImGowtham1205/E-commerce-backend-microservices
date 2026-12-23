package com.example.product_service.serviceTest;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import com.example.product_service.dto.ProductCleanUpRequest;
import com.example.product_service.service.ProductCleanupService;

@ExtendWith(MockitoExtension.class)
class ProductCleanupServiceTest {
	
	@Mock private KafkaTemplate<Long, Object> kafkaTemplate;
	@InjectMocks private ProductCleanupService cleanupService;
	
	@Test
	void productDeletedEventFailedToSentToBrokerTest() {
		ProductCleanUpRequest req = new ProductCleanUpRequest(1L);
		CompletableFuture<SendResult<Long, Object>> future = new CompletableFuture<>();
		future.completeExceptionally(new RuntimeException("Broker Down"));
		when(kafkaTemplate.send(eq("product.deleted"), anyLong(), any(ProductCleanUpRequest.class))).thenReturn(future);
		assertDoesNotThrow(() -> cleanupService.publishProductDeleted(req));
		verify(kafkaTemplate).send("product.deleted", 1L, req);
	}

	@Test
	void productDeletedEventSentToBrokerSuccessTest() {
		ProductCleanUpRequest req = new ProductCleanUpRequest(1L);
		RecordMetadata metaData = new RecordMetadata(new TopicPartition("product.deleted", 0), 0L, 0, 0L, 0, 0);
		var result = new SendResult<>(new ProducerRecord<Long, Object>("product.deleted", 1L, req), metaData);
		when(kafkaTemplate.send(eq("product.deleted"), anyLong(), any(ProductCleanUpRequest.class)))
			.thenReturn(CompletableFuture.completedFuture(result));
		assertDoesNotThrow(() -> cleanupService.publishProductDeleted(req));
		verify(kafkaTemplate).send("product.deleted", 1L, req);
	}
	
}

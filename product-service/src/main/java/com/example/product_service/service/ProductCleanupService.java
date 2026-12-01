package com.example.product_service.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.product_service.dto.ProductCleanUpRequest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProductCleanupService {

	private final KafkaTemplate<Long, Object> kafkaTemplate;
	
	public void publishProductDeleted(ProductCleanUpRequest req) {
		kafkaTemplate.send("product.deleted", req.getProductId(), req).whenComplete((result,ex) -> {
			if(ex != null)
				log.error("Failed To Send Product Deleted Event For ProductId : " + req.getProductId()
				+ " : " + ex.getMessage());
			else
				log.info("Product Deleted Event Delivered For ProductID : " + req.getProductId()
				+ " Partition : " + result.getRecordMetadata().partition());
		});
	}
	
}

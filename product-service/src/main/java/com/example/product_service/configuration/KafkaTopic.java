package com.example.product_service.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopic {
	
	@Value("${app.kafka.replicas:2}")
	private int replicas;
	@Value("${app.kafka.partitions:3}")
	private int partitions;
	
	@Bean
	NewTopic productDeletedTopic() {
		return TopicBuilder.name("product.deleted").partitions(partitions).replicas(replicas).build();
	}
	
}

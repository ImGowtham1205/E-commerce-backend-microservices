package com.example.MailService.configuration;

import java.util.List;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;

@Configuration
public class KafkaTopics {
	
	@Value("${app.kafka.replicas:2}")
	private int replicas;
	@Value("${app.kafka.partitions:3}")
	private int partitions;
	
	@Bean
	NewTopics deadLetterTopics() {
		return new KafkaAdmin.NewTopics(List.of("user.created.mail-service.DLT", "user.forgot-password.mail-service.DLT", 
				"user.deleted.mail-service.DLT", "admin.created.mail-service.DLT", "admin.forgot-password.mail-service.DLT", 
				"admin.deleted.mail-service.DLT", "order.created.mail-service.DLT", "order.cancelled.mail-service.DLT",
				"payment.verification-failed.DLT").stream()
				.map(n -> TopicBuilder.name(n).partitions(partitions).replicas(replicas).build())
				.toArray(NewTopic[]::new));
	}
	
}

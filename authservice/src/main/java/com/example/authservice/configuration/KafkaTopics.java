package com.example.authservice.configuration;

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
	NewTopics authTopics() {
		return new KafkaAdmin.NewTopics(List.of("user.created", "user.forgot-password", "user.deleted",
				"admin.created", "admin.forgot-password", "admin.deleted").stream()
				.map(n -> TopicBuilder.name(n).partitions(partitions).replicas(replicas).build())
				.toArray(NewTopic[]::new));
	}
	
}

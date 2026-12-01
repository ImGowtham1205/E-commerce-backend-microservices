package com.example.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.ObjectMapper;

@Configuration
public class ObjectMapperObject {
	
	@Bean
	ObjectMapper getObject() {
		return new ObjectMapper();
	}
	
}

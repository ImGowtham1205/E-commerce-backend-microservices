package com.example.cart_service.configuration;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.example.cart_service.repository.CartRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class WarmUp {
	
	private final StringRedisTemplate template;
	private final CartRepo cartRepo;
	
	@EventListener(ApplicationReadyEvent.class)
	public void warmUp() {
		try {
			
			log.info("DB WarmUp Started For Cart Service");
			cartRepo.findByUserId(0);
			cartRepo.findByUserId(0, PageRequest.of(0, 1));
			cartRepo.countByUserId(0);
			
			log.info("Redis WarmUp Started For Cart Service");
			template.hasKey("warm");
			
			log.info("All WarmUp Executed Successfully For Cart Service");
			
		}catch(Exception e) {
			log.error("Something Happens Wrong While WarmUp : " + e.getMessage());
		}
	}
	
}

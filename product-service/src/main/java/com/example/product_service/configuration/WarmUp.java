package com.example.product_service.configuration;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.example.product_service.repository.ProductRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class WarmUp {

	private final ProductRepo productRepo;
	private final StringRedisTemplate template;
	
	@EventListener(ApplicationReadyEvent.class)
	public void warmUp(){
		try {
			log.info("DB WarmUp Started For Product Service");
			
			productRepo.findByCategory("Warm", PageRequest.of(0, 1));
			productRepo.findById(0L);
			productRepo.findAllProducts(PageRequest.of(0, 1));
			productRepo.countByCategory("Warm");
			productRepo.count();
			
			log.info("Redis WarmUp Started For Auth Service");
			template.hasKey("warm");
			
			log.info("All WarmUp Executed Successfully For Product Service");
		}
		catch(Exception e) {
			log.error("Something Happens Wrong While WarmUp : " + e.getMessage());
		}
	}
	
}

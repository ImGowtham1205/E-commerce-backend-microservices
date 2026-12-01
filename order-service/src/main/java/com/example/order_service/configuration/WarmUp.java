package com.example.order_service.configuration;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.example.order_service.repository.OrdersRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class WarmUp {
	
	private final OrdersRepo orderRepo;
	private final StringRedisTemplate template;
	
	@EventListener(ApplicationReadyEvent.class)
	public void warmUp(){
		
		try {
			log.info("DB WarmUp Started For Order Service");
			orderRepo.findByUserId(0, PageRequest.of(0, 1));
			orderRepo.countByuserId(0);
			orderRepo.findAllOrders(PageRequest.of(0, 1));
			
			log.info("Redis WarmUp Started For Order Service");
			template.hasKey("warm");
			
			log.info("All WarmUp Executed Successfully For Order Service");
			
		}
		catch(Exception e) {
			log.error("Something Happens Wrong While WarmUp : " + e.getMessage());
		}
		
	}
	
}

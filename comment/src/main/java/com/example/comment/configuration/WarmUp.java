package com.example.comment.configuration;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.example.comment.repository.CommentRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class WarmUp {
	
	private final CommentRepo commentRepo;
	private final StringRedisTemplate template;
	
	@EventListener(ApplicationReadyEvent.class)
	public void warmUp(){
		
		try {
			log.info("DB WarmUp Started For Comment Service");
			commentRepo.countByProductid(0);
			commentRepo.findByProductid(0);
			
			log.info("Redis WarmUp Started For Comment Service");
			template.hasKey("warm");
			
			log.info("All WarmUp Executed Successfully For Comment Service");
			
		}
		catch(Exception e) {
			log.error("Something Happens Wrong While WarmUp : " + e.getMessage());
		}
		
	}
	
}

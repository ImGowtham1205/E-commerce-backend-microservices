package com.example.authservice.configuration;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.authservice.repository.AdminRepo;
import com.example.authservice.repository.UserRepo;
import com.example.authservice.repository.WarmUpRepo;
import com.example.authservice.service.JwtService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class WarmUp {
	
	private final UserRepo userRepo;
	private final AdminRepo adminRepo;
	private final WarmUpRepo warmRepo;
	private final PasswordEncoder encorder;
	private final JwtService jwtService;
	private final StringRedisTemplate template;
	
	@EventListener(ApplicationReadyEvent.class)
	public void warmUp() {
		try {
			
			log.info("DB WarmUp Started For Auth Service");
			userRepo.findByEmail("warmup@gmail.com");
			adminRepo.findByEmail("warmup@gmail.com");
			warmRepo.findByEmail("warmup@gmail.com");
			
			log.info("Redis WarmUp Started For Auth Service");
			template.hasKey("warm");
			
			log.info("Password Encorder WarmUp Started For Auth Service");
			encorder.matches("warm", encorder.encode("warm"));
			
			log.info("Jwt Token Generation WarmUp Started For Auth Service");
			jwtService.generateToken("warmup@gmail.com", "ROLE_DUMMY", 1, "Warm");
			
			log.info("All WarmUp Executed Successfully For Auth Service");
		}catch(Exception e) {
			log.error("Something Happens Wrong While WarmUp : " + e.getMessage());
		}
	}
	
}

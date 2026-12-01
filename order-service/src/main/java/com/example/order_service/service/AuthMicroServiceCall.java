package com.example.order_service.service;

import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import com.example.order_service.dto.UserCache;
import com.example.order_service.feign.AuthMicroService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class AuthMicroServiceCall {
	
	private final AuthMicroService authService;
	private final CacheManager cacheManager;
	
	@Retry(name = "authService", fallbackMethod = "userInfoFallBack")
	@CircuitBreaker(name = "authService")
	public UserCache userInfo() {
		log.info("Request sent to Auth service to get user info");
		return authService.userInfo();
	}
	
	@Retry(name = "redisAuthService", fallbackMethod = "redisUserinfoFallBack")
	@CircuitBreaker(name = "redisAuthService")
	public UserCache userInfoFromRedis(String email) {
		UserCache user = null;
		log.info("AuthService is down for that reason now request sent to Redis DB to fetch user details for email: " + email);
		if(cacheManager.getCache("user") != null) {
			user = cacheManager.getCache("user").get("user:" + email, UserCache.class);
			if(user != null)
				return user;
		}
		return user;
	}
	
	@SuppressWarnings("unused")
	private UserCache userInfoFallBack(Throwable t) {
		UserCache user = new UserCache();
		log.warn("Auth service is down. Returning empty user info. Error: {}", t.getMessage());
		return user;
	}
	
	@SuppressWarnings("unused")
	private UserCache redisUserinfoFallBack(String email, Throwable t) {
		UserCache user = new UserCache();
		log.warn("Unable To Fetch User Information from Redis DB for email: {}. Returning empty user info. Error: {}", email, t.getMessage());
		return user;
	}
	
}

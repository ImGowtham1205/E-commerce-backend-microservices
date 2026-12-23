package com.example.product_service.service;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@AllArgsConstructor
public class TokenService {
	
	private final CacheManager cacheManager;
	
	@Retry(name = "redisBlackList", fallbackMethod = "blackListFallBack")
	@CircuitBreaker(name = "redisBlackList")
	public boolean isBlackListed(String token) {
		log.info("Request sent to Redis DB for to check the token is valid or not");
		Cache cache = cacheManager.getCache("blacklisttokens");
		return cache != null && Boolean.TRUE.equals(cache.get(token, Boolean.class));
	}
	
	@SuppressWarnings("unused")
	private boolean blackListFallBack(String token, Throwable t) {
	    log.error("Blacklist check failed, failing closed: {}", t.getMessage());
	    return false;
	}
	
}

package com.example.product_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.product_service.service.TokenService;

import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;

@SpringBootTest(classes = TokenService.class, properties = {
		"resilience4j.retry.instances.redisBlackList.max-attempts = 3",
		"resilience4j.retry.instances.redisBlackList.wait-duration = 100ms"
})
@ImportAutoConfiguration({
	AopAutoConfiguration.class,
	CircuitBreakerAutoConfiguration.class,
	RetryAutoConfiguration.class
})
class TokenServiceFallbackTest {
	
	@MockitoBean private CacheManager cacheManager;
	@Autowired private TokenService tokenService;
	
	@Test
	void isBlackListedRedisDownReturnsFalseTest() {
		Cache mockCache = mock(Cache.class);
		when(cacheManager.getCache("blacklisttokens")).thenReturn(mockCache);
		when(mockCache.get("Token" , Boolean.class)).thenThrow(new RedisConnectionFailureException("Redis Down"));
		
		assertFalse(tokenService.isBlackListed("Token"));
		
		verify(cacheManager, times(3)).getCache("blacklisttokens");
		verify(mockCache, times(3)).get("Token", Boolean.class);
	}

}

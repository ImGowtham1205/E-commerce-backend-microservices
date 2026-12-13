package com.example.cart_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.example.cart_service.service.TokenService;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {
	
	@Mock private CacheManager cacheManager;
	@Mock private Cache cache;
	@InjectMocks private TokenService tokenService;
	
	@Test
	void isBlackListedTokenNotFoundTest() {
		when(cacheManager.getCache("blacklisttokens")).thenReturn(null);
		 assertFalse(tokenService.isBlackListed("token"));
	}
	@ParameterizedTest
	@CsvSource(value = {"true, true", "false, false", "null, false"}, nullValues = "null")
	void isBlackListedCacheValueTest(Boolean cached, boolean expected) {
		when(cacheManager.getCache("blacklisttokens")).thenReturn(cache);
		when(cache.get("token", Boolean.class)).thenReturn(cached);
		
		assertEquals(expected, tokenService.isBlackListed("token"));
	}
	
}

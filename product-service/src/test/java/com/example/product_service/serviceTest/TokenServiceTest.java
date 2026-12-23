package com.example.product_service.serviceTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.example.product_service.service.TokenService;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {
	
	@Mock private CacheManager cacheManager;
	@InjectMocks private TokenService tokenService;
	
	@Test
	void isBlackListedReturnTrueTest() {
		Cache mockCache = mock(Cache.class);
		when(cacheManager.getCache("blacklisttokens")).thenReturn(mockCache);
		when(mockCache.get("Token", Boolean.class)).thenReturn(true);
		
		assertTrue(tokenService.isBlackListed("Token"));
		verify(cacheManager).getCache("blacklisttokens");
		verify(mockCache).get("Token" , Boolean.class);
	}
	
	@Test
	void isBlackListedReturnFalseTest() {
		Cache mockCache = mock(Cache.class);
		when(cacheManager.getCache("blacklisttokens")).thenReturn(mockCache);
		when(mockCache.get("Token", Boolean.class)).thenReturn(false);
		
		assertFalse(tokenService.isBlackListed("Token"));
		verify(cacheManager).getCache("blacklisttokens");
		verify(mockCache).get("Token" , Boolean.class);
	}
	
	@Test
	void isBlackListedReturnsFalseWhenCacheIsNullTest() {
		when(cacheManager.getCache("blacklisttokens")).thenReturn(null);
		
		assertFalse(tokenService.isBlackListed("Token"));
		verify(cacheManager).getCache("blacklisttokens");
	
	}
	
}

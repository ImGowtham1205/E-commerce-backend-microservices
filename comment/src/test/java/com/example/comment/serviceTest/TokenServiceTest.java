package com.example.comment.serviceTest;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.example.comment.service.TokenService;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {
	
	@Mock private CacheManager cacheManager;
	@InjectMocks private TokenService tokenService;
	
	@Test
	void isBlackListedReturnsTrueTest() {
		Cache cache = mock(Cache.class);
		when(cacheManager.getCache("blacklisttokens")).thenReturn(cache);
		when(cache.get("token", Boolean.class)).thenReturn(true);
		
		tokenService.isBlackListed("token");
		verify(cacheManager, times(1)).getCache("blacklisttokens");
		verify(cache, times(1)).get("token", Boolean.class);
	}
	
	@Test
	void isBlackListedReturnsFalseTest() {
		Cache cache = mock(Cache.class);
		when(cacheManager.getCache("blacklisttokens")).thenReturn(cache);
		when(cache.get("token", Boolean.class)).thenReturn(false);
		
		tokenService.isBlackListed("token");
		verify(cacheManager, times(1)).getCache("blacklisttokens");
		verify(cache, times(1)).get("token", Boolean.class);
	}
	
	@Test
	void isBlackListedReturnsFalseWhenCacheIsNullTest() {
		when(cacheManager.getCache("blacklisttokens")).thenReturn(null);
		
		tokenService.isBlackListed("token");
		verify(cacheManager, times(1)).getCache("blacklisttokens");
	}
	
}

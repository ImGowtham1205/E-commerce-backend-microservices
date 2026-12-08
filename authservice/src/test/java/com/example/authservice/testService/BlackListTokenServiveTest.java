package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.authservice.model.BlackListedToken;
import com.example.authservice.repository.BlackListTokenRepo;
import com.example.authservice.service.BlackListTokenService;
import com.example.authservice.service.JwtService;

@ExtendWith(MockitoExtension.class)
class BlackListTokenServiveTest {
	
	@Mock private BlackListTokenRepo tokenRepo;
	@Mock private JwtService jwtService;
	@InjectMocks BlackListTokenService blackListTokenService;
	
	private static BlackListedToken blackListToken;
	private static Date date;
	
	@BeforeAll
	static void init() {
		blackListToken = new BlackListedToken();
		blackListToken.setToken("dummyToken");
		date = new Date(System.currentTimeMillis());
	}
	
	@Test
	void isBlackListedReturnTrueTest() {
		when(tokenRepo.existsByToken(anyString())).thenReturn(true);
		boolean result = blackListTokenService.isBlackListed(anyString());
		verify(tokenRepo, times(1)).existsByToken(anyString());
		assertTrue(result);
	}
	
	@Test
	void isBlackListedReturnFalseTest() {
		when(tokenRepo.existsByToken(anyString())).thenReturn(false);
		boolean result = blackListTokenService.isBlackListed(anyString());
		verify(tokenRepo, times(1)).existsByToken(anyString());
		assertFalse(result);
	}
	
	@Test
	void blackListTokenTest() {
		when(jwtService.extractExpiration(anyString())).thenReturn(date);
		when(tokenRepo.save(any(BlackListedToken.class))).thenReturn(blackListToken);
		
		boolean result = blackListTokenService.blackListToken("dummyToken");
		verify(jwtService, times(1)).extractExpiration(anyString());
		verify(tokenRepo, times(1)).save(any(BlackListedToken.class));
		assertTrue(result);
		
	}
	
}

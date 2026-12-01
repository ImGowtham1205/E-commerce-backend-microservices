package com.example.authservice.service;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.example.authservice.model.BlackListedToken;
import com.example.authservice.repository.BlackListTokenRepo;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class BlackListTokenService {
	
	private final BlackListTokenRepo tokenRepo;
	private final JwtService jwtService;
	
	@Cacheable(value = "blacklisttokens", key = "#token", unless = "#result == false")
	public boolean isBlackListed(String token) {
	    return tokenRepo.existsByToken(token);
	}
		
	@CachePut(value = "blacklisttokens", key = "#token")
	public boolean blackListToken(String token) {
		BlackListedToken b = new BlackListedToken();
		b.setToken(token);
		b.setExiprytime(jwtService.extractExpiration(token));
		log.info("Token blacklisted : " + token + "and cache updated successfully");
		tokenRepo.save(b);
		return true;
	}
}

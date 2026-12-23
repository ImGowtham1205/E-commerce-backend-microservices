package com.example.product_service.jwtTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.product_service.jwt.JwtService;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;

class JwtServiceTest {

	@Mock private HttpServletRequest request;
	private JwtService jwtService;
	
	@BeforeEach
	void setUp() {
		jwtService = new JwtService();
		ReflectionTestUtils.setField(jwtService, "secretkey", "zABiXSm7qRJpWdNX44M9ggZ3yCDzeTqDoKImP5XEGsQ=");
		jwtService.init();
	}
	
	@Test
	void generateTokenTest() {
		assertNotNull(jwtService.generateToken("test@gmail.com", "ROLE_USER", "Test", 1L));
	}
	
	@Test
	void extractEmailTest() {
		String token = jwtService.generateToken("test@gmail.com", "ROLE_USER", "Test", 1L);
		assertNotNull(token);
		assertEquals("test@gmail.com", jwtService.extractEmail(token));
	}
	
	@Test
	void extractRoleTest() {
		String token = jwtService.generateToken("test@gmail.com", "ROLE_USER", "Test", 1L);
		assertNotNull(token);
		assertEquals("ROLE_USER", jwtService.extractRole(token));
	}
	
	@Test
	void extractNameTest() {
		String token = jwtService.generateToken("test@gmail.com", "ROLE_USER", "Test", 1L);
		assertNotNull(token);
		assertEquals("Test", jwtService.extractName(token));
	}
	
	@Test
	void extractIdTest() {
		String token = jwtService.generateToken("test@gmail.com", "ROLE_USER", "Test", 1L);
		assertNotNull(token);
		assertEquals(1L, jwtService.extractUserId(token));
	}
	
	@Test
	void validateTokenReturnsTrueTest() {
		String token = jwtService.generateToken("test@gmail.com", "ROLE_USER", "Test", 1L);
		assertNotNull(token);
		assertEquals(true, jwtService.validateToken(token));
	}
	
	@Test
	void validateTokenReturnsFalseTest() {
		SecretKey key = (SecretKey) ReflectionTestUtils.getField(jwtService, "key");
		String expiredToken = Jwts.builder()
					.subject("test@gmail.com")
					.issuedAt(new Date(System.currentTimeMillis() -2 * 60 * 60 * 1000))
					.expiration(new Date(System.currentTimeMillis() - 60 * 60 * 1000))
					.signWith(key)
					.compact();
		assertNotNull(expiredToken);
		assertFalse(jwtService.validateToken(expiredToken));
	}

}

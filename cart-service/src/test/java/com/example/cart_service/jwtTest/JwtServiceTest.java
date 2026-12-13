package com.example.cart_service.jwtTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.cart_service.jwt.JwtService;

import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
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
	void getTokenReturnsTokenTest() {
		when(request.getHeader("Authorization")).thenReturn("Bearer token");
		assertEquals("token", jwtService.getToken(request));
		verify(request, times(1)).getHeader("Authorization");
	}
	
	@Test
	void getTokenGetHeaderMethodReturnsNullTest() {
		when(request.getHeader("Authorization")).thenReturn(null);
		assertNull(jwtService.getToken(request));
		verify(request, times(1)).getHeader("Authorization");
	}
	
	@Test
	void getTokenGetHeaderMethodReturnsNotStartWithBearerTest() {
		when(request.getHeader("Authorization")).thenReturn("No token");
		assertNull(jwtService.getToken(request));
		verify(request, times(1)).getHeader("Authorization");
	}
	
	@Test
	void generateTokenTest() {
		assertNotNull(jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 0, "Test"));
	}
	
	@Test
	void extractEmailTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 0, "Test");
		assertNotNull(token);
		assertEquals("dummy@gmail.com", jwtService.extractEmail(token));
	}
	
	@Test
	void extractRoleTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 0, "Test");
		assertNotNull(token);
		assertEquals("ROLE_USER", jwtService.extractRole(token));
	}
	
	@Test
	void extractIdTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 0, "Test");
		assertNotNull(token);
		assertEquals(0L, jwtService.extractUserId(token));
	}
	
	@Test
	void extractNameTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 0, "Test");
		assertNotNull(token);
		assertEquals("Test", jwtService.extractName(token));
	}
	
	@Test
	void validateTokenReturnsTrueTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 0, "Test");
		assertNotNull(token);
		assertTrue(jwtService.validateToken(token));
	}
	
	@Test
	void validateTokenReturnsFalseWhenExpiredTest() {
	    SecretKey key = (SecretKey) ReflectionTestUtils.getField(jwtService, "key");
	    String expiredToken = Jwts.builder()
	            .subject("dummy@gmail.com")
	            .issuedAt(new Date(System.currentTimeMillis() - 2 * 60 * 60 * 1000))
	            .expiration(new Date(System.currentTimeMillis() - 60 * 60 * 1000))
	            .signWith(key)
	            .compact();
	  
	    assertFalse(jwtService.validateToken(expiredToken));
	}
	
}

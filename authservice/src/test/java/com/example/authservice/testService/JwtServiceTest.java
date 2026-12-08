package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.authservice.service.JwtService;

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
	void generateTokenTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		assertNotNull(token);
	}
	
	@Test
	void extractEmailTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		String email = jwtService.extractEmail(token);
		assertEquals("dummy@gmail.com", email);
	}
	
	@Test
	void extractRoleTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		String role = jwtService.extractRole(token);
		assertEquals("ROLE_USER", role);
	}
	
	@Test
	void extractIdTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		long id = jwtService.extractUserId(token);
		assertEquals(1L, id);
	}
	
	@Test
	void extractNameTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		String name = jwtService.extractName(token);
		assertEquals("Test", name);
	}
	
	@Test
	void getTokenTest() {
		when(request.getHeader("Authorization")).thenReturn("Bearer token");
		String token = jwtService.getToken(request);
		assertEquals("token", token);
	}
	
	@Test
	void getTokenReturnNullTest() {
		when(request.getHeader("Authorization")).thenReturn(null);
		String token = jwtService.getToken(request);
		assertNull(token);
	}
	
	@Test
	void getTokenNotStartWithBearerTest() {
		when(request.getHeader("Authorization")).thenReturn("Not token");
		String token = jwtService.getToken(request);
		assertNull(token);
	}
	
	@Test
    void validateTokenReturnsTrueTest() {
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
		UserDetails userDetails = new User("dummy@gmail.com", "password", List.of(authority));
		boolean result = jwtService.validateToken(token, userDetails);
		assertTrue(result);
    }
	
	@Test
	void validateTokenReturnsFalseDueToUserNameMisMatchTest(){
		String token = jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test");
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
		UserDetails userDetails = new User("invalid@gmail.com", "password", List.of(authority));
		boolean result = jwtService.validateToken(token, userDetails);
		assertFalse(result);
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
	    GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
	    UserDetails userDetails = new User("dummy@gmail.com", "password", List.of(authority));

	    assertFalse(jwtService.validateToken(expiredToken, userDetails));
	}
	
}

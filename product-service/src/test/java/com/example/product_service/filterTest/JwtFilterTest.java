package com.example.product_service.filterTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.product_service.filter.JwtFilter;
import com.example.product_service.jwt.JwtService;
import com.example.product_service.service.TokenService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {
	
	@Mock private JwtService jwtService;
    @Mock private TokenService tokenService;
    @Mock private FilterChain filterChain;
    
	private MockHttpServletRequest request;
	private MockHttpServletResponse response;
	private JwtFilter jwtFilter;
	
	@BeforeEach
	void setUp() {
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
		jwtFilter = new JwtFilter(jwtService, tokenService);
		clearSecurityContext();
	}
    
	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}
	
	@Test
	void publicApiFoundTest() throws Exception {
		request.setRequestURI("/api/products/details/1");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain).doFilter(request, response);
		verifyNoInteractions(jwtService, tokenService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void missingHeaderTest() throws Exception {
		request.setRequestURI("/api/test");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain).doFilter(request, response);
		verifyNoInteractions(jwtService, tokenService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void HeaderMismatchTest() throws Exception {
		request.setRequestURI("/api/test");
		request.addHeader("Authorization", "Mismatch Token");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain).doFilter(request, response);
		verifyNoInteractions(jwtService, tokenService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void expiredTokenFoundTest() throws Exception {
		request.setRequestURI("/api/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(false);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService).validateToken("Token");
		verifyNoInteractions(tokenService, filterChain);
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("Expired JWT", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void blackListedTokenFoundTest() throws Exception {
		request.setRequestURI("/api/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(true);
		when(tokenService.isBlackListed("Token")).thenReturn(true);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService).validateToken("Token");
		verify(tokenService).isBlackListed("Token");
		verifyNoInteractions(filterChain);
		assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
		assertEquals("Blacklisted JWT", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void exceptionHandledDuringTokenValidationTest() throws Exception {
		request.setRequestURI("/api/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenThrow(new JwtException("Error Occured"));
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService).validateToken("Token");
		verifyNoInteractions(tokenService, filterChain);
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("JWT Error: Error Occured", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void authenticationSetSuccessTest() throws Exception {
		request.setRequestURI("/api/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(true);
		when(tokenService.isBlackListed("Token")).thenReturn(false);
		when(jwtService.extractEmail("Token")).thenReturn("test@gmail.com");
		when(jwtService.extractRole("Token")).thenReturn("ROLE_TEST");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		UsernamePasswordAuthenticationToken auth =
				(UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
		
		verify(jwtService).validateToken("Token");
		verify(tokenService).isBlackListed("Token");
		verify(jwtService).extractEmail("Token");
		verify(jwtService).extractRole("Token");
		verify(filterChain).doFilter(request, response);
		assertNotNull(auth);
		assertEquals("test@gmail.com",auth.getPrincipal());
		assertEquals("Token", auth.getCredentials());
		assertEquals(List.of(new SimpleGrantedAuthority("ROLE_TEST")), List.copyOf(auth.getAuthorities()));
	}
	
}

package com.example.comment.filterTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.comment.filter.JwtFilter;
import com.example.comment.jwt.JwtService;
import com.example.comment.service.TokenService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {
	
	@Mock private JwtService jwtService;
	@Mock private TokenService tokenService;
	@Mock FilterChain filterChain;
	 
	private JwtFilter jwtFilter;
	private MockHttpServletRequest request;
	private MockHttpServletResponse response;
	
	@BeforeEach
	void setUp() {
		jwtFilter = new JwtFilter(jwtService, tokenService);
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
		clearSecurityContext();
	}
	
	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}
	
	@Test
	void missingAuthHeaderTest() throws Exception {
		request.setRequestURI("/test");
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, tokenService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void MismatchAuthHeaderTest() throws Exception {
		request.setRequestURI("/test");
		request.addHeader("Authorization", "Mismatch Token");
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, tokenService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void expiredTokenFoundTest() throws Exception {
		request.setRequestURI("/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(false);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, never()).doFilter(request, response);
		verify(jwtService, times(1)).validateToken("Token");
		verifyNoInteractions(tokenService);
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("Expired JWT", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void BlackListedTokenFoundTest() throws Exception {
		request.setRequestURI("/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(true);
		when(tokenService.isBlackListed("Token")).thenReturn(true);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, never()).doFilter(request, response);
		verify(jwtService, times(1)).validateToken("Token");
		verify(tokenService, times(1)).isBlackListed("Token");
		assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
		assertEquals("BlackListed JWT", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void exceptionDuringTokenProcessingTest() throws Exception {
		request.setRequestURI("/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenThrow(new JwtException("Token processing error"));
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService, times(1)).validateToken("Token");
		verify(filterChain, never()).doFilter(request, response);
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("JWT Error: Token processing error", response.getErrorMessage());
	}
	
	@Test
	void authenticationSetSuccessTest() throws Exception {
		request.setRequestURI("/test");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(true);
		when(tokenService.isBlackListed("Token")).thenReturn(false);
		when(jwtService.extractEmail("Token")).thenReturn("test@gmail.com");
		when(jwtService.extractRole("Token")).thenReturn("ROLE_USER");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		UsernamePasswordAuthenticationToken auth = 
				(UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
		
		verify(filterChain, times(1)).doFilter(request, response);
		verify(jwtService, times(1)).validateToken("Token");
		verify(tokenService, times(1)).isBlackListed("Token");
		verify(jwtService, times(1)).extractEmail("Token");
		verify(jwtService, times(1)).extractRole("Token");
		assertEquals("test@gmail.com", auth.getPrincipal());
	}
	
}
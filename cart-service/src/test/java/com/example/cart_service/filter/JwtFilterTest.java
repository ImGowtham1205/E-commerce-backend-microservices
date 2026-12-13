package com.example.cart_service.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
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

import com.example.cart_service.jwt.JwtService;
import com.example.cart_service.service.TokenService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {
	
	@Mock private JwtService jwtService;
	@Mock private TokenService tokenservice;
    @Mock private FilterChain filterChain;
    
    private JwtFilter jwtFilter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
	
    @BeforeEach
    void setUp() {
    	jwtFilter = new JwtFilter(jwtService, tokenservice);
    	request = new MockHttpServletRequest();
    	response = new MockHttpServletResponse();
    	clearContext();
    }
    
    @AfterEach
    void clearContext() {
    	SecurityContextHolder.clearContext();
    }
    
	@Test
	void getHeaderReturnsNullTest() throws ServletException, IOException {
		request.setRequestURI("/api/user/addtocart");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, times(1)).doFilter(request, response);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
		verifyNoInteractions(jwtService, tokenservice);
	}
	
	@Test
	void getHeaderReturnMisMatchHeaderTest() throws ServletException, IOException {
		request.setRequestURI("/api/user/addtocart");
		request.addHeader("Authorization", "Mismatch Token");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, times(1)).doFilter(request, response);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
		verifyNoInteractions(jwtService, tokenservice);
	}
	
	@Test
	void expiredTokenFoundTest() throws ServletException, IOException {
		request.setRequestURI("/api/user/addtocart");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(false);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService, times(1)).validateToken("Token");
		verifyNoInteractions(filterChain, tokenservice);
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("Invalid JWT", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void blackListTokenFoundTest() throws Exception {
		request.setRequestURI("/api/user/addtocart");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(true);
		when(tokenservice.isBlackListed("Token")).thenReturn(true);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService, times(1)).validateToken("Token");
		verify(tokenservice, times(1)).isBlackListed("Token");
		assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
		assertEquals("Expired JWT Token", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
		
	}
	
	@Test
	void authenticationSetSuccessTest() throws Exception {
		request.setRequestURI("/api/user/addtocart");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenReturn(true);
		when(tokenservice.isBlackListed("Token")).thenReturn(false);
		when(jwtService.extractEmail("Token")).thenReturn("dummy@gmail.com");
		when(jwtService.extractRole("Token")).thenReturn("ROLE_TEST");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		UsernamePasswordAuthenticationToken auth =
	            (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
		
		verify(jwtService, times(1)).validateToken("Token");
		verify(tokenservice, times(1)).isBlackListed("Token");
		verify(jwtService, times(1)).extractEmail("Token");
		verify(jwtService, times(1)).extractRole("Token");
		assertNotNull(auth);
		assertEquals("dummy@gmail.com", auth.getPrincipal());
		assertEquals("Token", auth.getCredentials());
		assertEquals(List.of(new SimpleGrantedAuthority("ROLE_TEST")), List.copyOf(auth.getAuthorities()));
		verify(filterChain, times(1)).doFilter(request, response);
	}
	
	@Test
	void execeptionHandledTest() throws Exception {
		request.setRequestURI("/api/user/addtocart");
		request.addHeader("Authorization", "Bearer Token");
		when(jwtService.validateToken("Token")).thenThrow(new JwtException("Error occured"));
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
		verifyNoInteractions(tokenservice, filterChain);
		verify(jwtService, times(1)).validateToken("Token");
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("JWT Error: Error occured", response.getErrorMessage());
	}
	
}

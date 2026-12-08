package com.example.authservice.jwtFilterTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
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
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.authservice.filter.JwtFilter;
import com.example.authservice.service.BlackListTokenService;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {
	
	@Mock private JwtService jwtService;
    @Mock private UsersService userService;
    @Mock private BlackListTokenService blackListService;
    @Mock private FilterChain filterChain;
    
    private JwtFilter jwtFilter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    
    @BeforeEach
    void setUp() {
        jwtFilter = new JwtFilter(jwtService, userService, blackListService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        clearContext();
    }
    
    @AfterEach
    void clearContext() {
    	SecurityContextHolder.clearContext();
    }
    
	@Test
	void OAuth2UrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/oauth2");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void loginOAuth2UrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/login/oauth2");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void authLoginUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/auth/login");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void authForgotpasswordUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/auth/forgot-password");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void authRegisterUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/auth/register");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void authResetpasswordUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/auth/reset-password");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void actuatorUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/actuator/health");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void errorUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/error");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void favicon_icoUrlSecurityByPassTest() throws ServletException, IOException {
		request.setRequestURI("/favicon.ico");
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(filterChain, times(1)).doFilter(request, response);
		verifyNoInteractions(jwtService, blackListService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void noAuthorizationHeaderFoundTest() throws ServletException, IOException {
		request.setRequestURI("/auth/api/user/changepassword");	
		
		jwtFilter.doFilterInternal(request, response, filterChain);
	
		verifyNoInteractions(jwtService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void headerNotStartWithBearerTest() throws Exception {
		request.setRequestURI("/auth/api/user/changepassword");	
		request.addHeader("Authorization", "Noheader token");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verifyNoInteractions(jwtService, userService);
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void validAuthorizationHeaderTest() throws Exception {
		request.setRequestURI("/auth/api/user/changepassword");	
		request.addHeader("Authorization", "Bearer token");
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(filterChain, times(1)).doFilter(request, response);
	}
	
	@Test
	void extractEmailThrowsJwtExceptionTest() throws Exception {
		request.setRequestURI("/auth/api/user/changepassword");	
		request.addHeader("Authorization", "Bearer token");
		when(jwtService.extractEmail(anyString())).thenThrow(JwtException.class);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService, times(1)).extractEmail(anyString());
		assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
		assertEquals("Invalid or expired token", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void blackListedTokenFoundTest() throws ServletException, IOException {
		request.setRequestURI("/auth/api/user/changepassword");	
		request.addHeader("Authorization", "Bearer token");
		when(jwtService.extractEmail(anyString())).thenReturn("dummy@gmail.com");
		when(blackListService.isBlackListed(anyString())).thenReturn(true);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		verify(jwtService, times(1)).extractEmail(anyString());
		verify(blackListService , times(1)).isBlackListed(anyString());
		assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
		assertEquals("Token is invalidated", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
	void expiredTokenFoundTest() throws ServletException, IOException {
		request.setRequestURI("/auth/api/user/changepassword");	
		request.addHeader("Authorization", "Bearer token");
		
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
		UserDetails userDetails = new User("dummy@gmail.com", "password", List.of(authority));
		
		when(jwtService.extractEmail(anyString())).thenReturn("dummy@gmail.com");
		when(blackListService.isBlackListed(anyString())).thenReturn(false);
		when(jwtService.validateToken(anyString(), any(UserDetails.class))).thenReturn(false);
		when(userService.loadUserByUsername(anyString())).thenReturn(userDetails);
		
		jwtFilter.doFilterInternal(request, response, filterChain);
		
		verify(jwtService, times(1)).extractEmail(anyString());
		verify(blackListService , times(1)).isBlackListed(anyString());
		verify(jwtService, times(1)).validateToken(anyString(), any(UserDetails.class));
		assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
		assertEquals("Expired token", response.getErrorMessage());
		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}
	
	@Test
    void existingAuthenticationSkipsUserLoadTest() throws Exception {
        request.setRequestURI("/auth/profile");
        request.addHeader("Authorization", "Bearer token");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("someone", null, List.of()));

        when(jwtService.extractEmail(anyString())).thenReturn("dummy@gmail.com");
        when(blackListService.isBlackListed(anyString())).thenReturn(false);

        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(userService, never()).loadUserByUsername(anyString());
        verify(jwtService, times(1)).extractEmail(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
        verify(blackListService, times(1)).isBlackListed(anyString());
    }
	
	@Test
	void validTokenSetsAuthenticationTest() throws Exception {
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
		UserDetails userDetails = new User("dummy@gmail.com", "password", List.of(authority));
		request.setRequestURI("/auth/profile");
        request.addHeader("Authorization", "Bearer token");
        
        when(jwtService.extractEmail(anyString())).thenReturn("dummy@gmail.com");
        when(blackListService.isBlackListed(anyString())).thenReturn(false);
		when(userService.loadUserByUsername(anyString())).thenReturn(userDetails);
		when(jwtService.validateToken(anyString(), any(UserDetails.class))).thenReturn(true);
		
        jwtFilter.doFilterInternal(request, response, filterChain);
        
        UsernamePasswordAuthenticationToken auth =
	            (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        
        verify(jwtService, times(1)).extractEmail(anyString());
        verify(blackListService, times(1)).isBlackListed(anyString());
        verify(userService, times(1)).loadUserByUsername(anyString());
        verify(jwtService, times(1)).validateToken(anyString(), any(UserDetails.class));
        assertNotNull(auth);
        assertEquals(userDetails, auth.getPrincipal());
        verify(filterChain, times(1)).doFilter(request, response);
	}
	
}

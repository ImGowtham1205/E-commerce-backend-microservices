package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.config.TestOidcConfig;
import com.example.authservice.configuration.SecurityConfig;
import com.example.authservice.controller.LogoutController;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.BlackListTokenService;
import com.example.authservice.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;

@WebMvcTest(value = LogoutController.class)
@Import({SecurityConfig.class, TestOidcConfig.class})
@TestInstance(Lifecycle.PER_CLASS)
class LogoutControllerTest {
	
	@MockitoBean private JwtService jwtService;
	@MockitoBean private BlackListTokenService blackListTokenService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private OAuth2SuccessHandler successhandler;
	@MockitoBean private OAuth2Service OAuth2Service;
	@MockitoBean private UserDetailsService userDetails;
	
	@Autowired MockMvc mockMvc;
	
	private String token;
	
	@BeforeEach
	void setUpFilter() throws Exception {
		doAnswer(inv -> {
			FilterChain chain = inv.getArgument(2);
			chain.doFilter(inv.getArgument(0), inv.getArgument(1));
			return null;
		}).when(jwtFilter).doFilter(any(), any(), any());
	}
	
	@BeforeAll
	void init() {
		token = "dummyToken";
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userLogoutTokenTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(blackListTokenService.blackListToken(anyString())).thenReturn(true);
		
		mockMvc.perform(post("/auth/api/user/logout"))
			.andExpect(status().isOk());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void adminLogoutTokenTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(blackListTokenService.blackListToken(anyString())).thenReturn(true);
		
		mockMvc.perform(post("/auth/api/admin/logout"))
			.andExpect(status().isOk());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void userApiRoleMisMatchLogoutTokenTest() throws Exception {
		mockMvc.perform(post("/auth/api/user/logout"))
		.andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void adminApiRoleMisMatchLogoutTokenTest() throws Exception {
		mockMvc.perform(post("/auth/api/admin/logout"))
		.andExpect(status().isForbidden());
	}
	
}

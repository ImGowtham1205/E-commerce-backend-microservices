package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.config.TestOidcConfig;
import com.example.authservice.configuration.SecurityConfig;
import com.example.authservice.controller.HomeController;
import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;

@WebMvcTest(value = HomeController.class)
@Import({SecurityConfig.class, TestOidcConfig.class})
@AutoConfigureMockMvc
@TestInstance(Lifecycle.PER_CLASS)
class HomeControllerTest {
	
	@MockitoBean private JwtService jwtService;
	@MockitoBean private UsersService userService;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private OAuth2SuccessHandler successhandler;
	@MockitoBean private OAuth2Service OAuth2Service;
	
	@Autowired MockMvc mockmvc;
	
	private UserCache userCache;
	private AdminCache adminCache;
	private String token;
	private String email;
	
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
		userCache = new UserCache();
		userCache.setName("Test");
		adminCache = new AdminCache();
		adminCache.setAdminName("Test");
		token = "dummyToken";
		email = "dummy@gmail.com";
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userGreetTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getUser(anyString())).thenReturn(userCache);
		
		mockmvc.perform(get("/auth/api/user/home"))
				.andExpectAll(status().isOk(), content().string("Welcome , Test"));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void admibGreetTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getAdmin(anyString())).thenReturn(adminCache);
		
		mockmvc.perform(get("/auth/api/admin/home"))
				.andExpectAll(status().isOk(), content().string("Welcome , Test"));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void userApiRoleMisMatchGreetTest() throws Exception {
		mockmvc.perform(get("/auth/api/user/home"))
				.andExpectAll(status().isForbidden());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void adminApiRoleMisMatchGreetTest() throws Exception {
		mockmvc.perform(get("/auth/api/admin/home"))
				.andExpectAll(status().isForbidden());
	}
	
}

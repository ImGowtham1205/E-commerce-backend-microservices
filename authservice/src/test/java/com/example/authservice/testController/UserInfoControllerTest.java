package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
import com.example.authservice.controller.UserInfoController;
import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;

@WebMvcTest(value = UserInfoController.class)
@AutoConfigureMockMvc
@TestInstance(Lifecycle.PER_CLASS)
@Import({SecurityConfig.class, TestOidcConfig.class})
class UserInfoControllerTest {
	
	@MockitoBean private JwtService jwtService;
	@MockitoBean private UsersService userService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private OAuth2SuccessHandler successhandler;
	@MockitoBean private OAuth2Service OAuth2Service;
	
	@Autowired MockMvc mockMvc;
	
	private String token;
	private String email;
	private UserCache userCache;
	private AdminCache adminCache;
	
	@BeforeEach
	void setUpFilter() throws Exception {
		doAnswer(inv -> {
			FilterChain chain = inv.getArgument(2);
			chain.doFilter(inv.getArgument(0), inv.getArgument(1));
			return null;
		}).when(jwtFilter).doFilter(any(), any(), any());;
	}
	
	@BeforeAll
	void init() {
		token = "dummyToken";
		email = "dummy@gmail.com";
		userCache = new UserCache();
		userCache.setId(1L);
		userCache.setEmail(email);
		adminCache = new AdminCache();
		adminCache.setId(1L);
		adminCache.setEmail(email);
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_WARM"})
	void userInfoRoleMatchTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getUser(anyString())).thenReturn(userCache);
		
		mockMvc.perform(get("/auth/api/user/userinfo"))
		.andExpectAll(
				status().isOk(),
				jsonPath("$.id").value(1),
				jsonPath("$.email").value(email));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void userInfoRoleMisMatchTest() throws Exception {
		mockMvc.perform(get("/auth/api/user/userinfo"))
		.andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_ADMIN", "ROLE_WARM"})
	void adminInfoRoleMatchTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getAdmin(anyString())).thenReturn(adminCache);
		
		mockMvc.perform(get("/auth/api/admin/admininfo"))
		.andExpectAll(
				status().isOk(),
				jsonPath("$.id").value(1),
				jsonPath("$.email").value(email));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void adminInfoRoleMisMatchTest() throws Exception {
		mockMvc.perform(get("/auth/api/admin/admininfo"))
		.andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(authorities = {"ROLE_USER", "ROLE_ADMIN"})
	void findByUserIdRoleMatchTest() throws Exception {
		when(userService.getUserById(anyLong())).thenReturn(userCache);
		
		mockMvc.perform(get("/auth/api/user/1"))
			.andExpectAll(
					status().isOk(),
					jsonPath("$.id").value(1),
					jsonPath("$.email").value(email));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_WARM")
	void findByUserIdRoleMisMatchTest() throws Exception {
		when(userService.getUserById(anyLong())).thenReturn(userCache);
		
		mockMvc.perform(get("/auth/api/user/1"))
			.andExpectAll(status().isForbidden());
	}
	
}

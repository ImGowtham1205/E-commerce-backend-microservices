package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.config.TestOidcConfig;
import com.example.authservice.configuration.SecurityConfig;
import com.example.authservice.controller.PasswordController;
import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.PasswordOtpService;
import com.example.authservice.service.PasswordService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(PasswordController.class)
@Import({SecurityConfig.class, TestOidcConfig.class})
@AutoConfigureMockMvc
@TestInstance(Lifecycle.PER_CLASS)
class ChangePasswordControllerTest {
	
	@MockitoBean private PasswordService passwordService;
	@MockitoBean private JwtService jwtService;
	@MockitoBean private UsersService userService;
	@MockitoBean private PasswordOtpService passwordOtpService;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private PasswordEncoder encorder;
	@MockitoBean private OAuth2SuccessHandler successhandler;
	@MockitoBean private OAuth2Service OAuth2Service;
	
	@Autowired private MockMvc mockMvc;
	
	private ObjectMapper mapper;
	private Map<String,String> request;
	private String jsonRequest;
	private String token;
	private String email;
	private Users user;
	private UserCache userCache;
	private Admins admin;
	private AdminCache adminCache;
	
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
		mapper = new ObjectMapper();
		request = new HashMap<>();
		token = "dummyToken";
		email = "dummy@gmail.com";
		user = new Users();
		user.setPassword("password");
		userCache = new UserCache();
		admin = new Admins();
		adminCache = new AdminCache();
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userChangePasswordSuccessTest() throws Exception {
		request.put("currentpassword", "698745");
		request.put("newpassword", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(passwordService.checkCurrentPassword(any(Users.class), anyString())).thenReturn(true);
		when(passwordService.changepassword(any(Users.class))).thenReturn(userCache);
		
		mockMvc.perform(put("/auth/api/user/changepassword")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Password Updated Successfully"));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userChangePasswordMisMatchTest() throws Exception {
		request.put("currentpassword", "698745");
		request.put("newpassword", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(passwordService.checkCurrentPassword(any(Users.class), anyString())).thenReturn(false);
		
		mockMvc.perform(put("/auth/api/user/changepassword")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(
						status().isBadRequest(), 
						jsonPath("$.status").value("400"),
						jsonPath("$.error").value("Bad Request"),
						jsonPath("$.message").value("Current Password Doesn't Match"),
						jsonPath("$.path").value("/auth/api/user/changepassword"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void adminChangePasswordSuccessTest() throws Exception {
		request.put("currentpassword", "698745");
		request.put("newpassword", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getAdminEntity(anyString())).thenReturn(admin);
		when(passwordService.checkCurrentPassword(any(Admins.class), anyString())).thenReturn(true);
		when(passwordService.changepassword(any(Admins.class))).thenReturn(adminCache);
		
		mockMvc.perform(put("/auth/api/admin/changepassword")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Password Updated Successfully"));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void adminChangePasswordMisMatchTest() throws Exception {
		request.put("currentpassword", "698745");
		request.put("newpassword", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getAdminEntity(anyString())).thenReturn(admin);
		when(passwordService.checkCurrentPassword(any(Admins.class), anyString())).thenReturn(false);
		
		mockMvc.perform(put("/auth/api/admin/changepassword")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(
						status().isBadRequest(),
						jsonPath("$.status").value("400"),
						jsonPath("$.error").value("Bad Request"),
						jsonPath("$.message").value("Current Password Doesn't Match"),
						jsonPath("$.path").value("/auth/api/admin/changepassword"));
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void userApiRoleMisMatchChangePasswordTest() throws Exception {
		request.put("currentpassword", "698745");
		request.put("newpassword", "password");
		jsonRequest = mapper.writeValueAsString(request);
				
		mockMvc.perform(put("/auth/api/user/changepassword")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isForbidden());
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void adminApiRoleMisMatchChangePasswordTest() throws Exception {
		request.put("currentpassword", "698745");
		request.put("newpassword", "password");
		jsonRequest = mapper.writeValueAsString(request);
				
		mockMvc.perform(put("/auth/api/admin/changepassword")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isForbidden());
	}
	
}

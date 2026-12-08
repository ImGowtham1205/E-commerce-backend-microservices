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
import com.example.authservice.controller.UserProfileCompleteController;
import com.example.authservice.dto.UserCache;
import com.example.authservice.exception.PhoneNumberAlreadyExistsException;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.model.Users;
import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = UserProfileCompleteController.class)
@AutoConfigureMockMvc
@TestInstance(Lifecycle.PER_CLASS)
@Import({SecurityConfig.class, TestOidcConfig.class})
class UserProfileCompleteControllerTest {
	
	@MockitoBean private JwtService jwtService;
	@MockitoBean private UsersService userService;
	@MockitoBean private PasswordEncoder encorder;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private OAuth2SuccessHandler successhandler;
	@MockitoBean private OAuth2Service OAuth2Service;
	
	@Autowired MockMvc mockMvc;
	
	private Map<String,String> request;
	private ObjectMapper mapper;
	private String jsonRequest;
	private String token;
	private String email;
	private Users user;
	private UserCache userCache;
	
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
		mapper = new ObjectMapper();
		request = new HashMap<>();
		request.put("password", "password");
		request.put("address", "dummyAddress");
		request.put("phoneno", "9874563214");
		jsonRequest = mapper.writeValueAsString(request);
		token = "dummyToken";
		email = "dummy@gmail.com";
		user = new Users();
		userCache = new UserCache();
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userRoleMatchProfileCompleteSuccessTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(userService.updateUserProfile(any(Users.class))).thenReturn(userCache);
		
		mockMvc.perform(put("/auth/api/user/complete-profile")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Profile completed successfully!"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userRoleMatchThrowsPhonenoAlreadyExistExceptionTest() throws Exception {
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(userService.updateUserProfile(any(Users.class)))
			.thenThrow(new PhoneNumberAlreadyExistsException("Phone number already exists"));
		
		mockMvc.perform(put("/auth/api/user/complete-profile")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
		.andExpectAll(
				status().isConflict(), 
				jsonPath("$.status").value("409"),
				jsonPath("$.error").value("Conflict"),
				jsonPath("$.message").value("Phone number already exists"),
				jsonPath("$.path").value("/auth/api/user/complete-profile"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void userRoleMisMatchTest() throws Exception {
		
		mockMvc.perform(put("/auth/api/user/complete-profile")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isForbidden());
		
	}
	
}

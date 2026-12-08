package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.config.TestOidcConfig;
import com.example.authservice.configuration.SecurityConfig;
import com.example.authservice.controller.AccountDeletionController;
import com.example.authservice.exception.PasswordNotMatchException;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.oauth.OAuth2Service;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.AccountDeletionService;
import com.example.authservice.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = AccountDeletionController.class)
@AutoConfigureMockMvc
@TestInstance(Lifecycle.PER_CLASS)
@Import({SecurityConfig.class, TestOidcConfig.class})
class AccountDeletionControllerTest {
	
	@MockitoBean private JwtService jwtService;
	@MockitoBean private AccountDeletionService accountDeletionService;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private OAuth2SuccessHandler successhandler;
	@MockitoBean private OAuth2Service OAuth2Service;
	@MockitoBean private UserDetailsService userDetails;
	
	@Autowired MockMvc mockMvc;
	
	private Users user;
	private Admins admin;
	private ObjectMapper mapper;
	private String jsonRequest;
	private String token;
	private String email;
	private String password;
	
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
		password = "password";
		user = new Users();
		user.setPassword(password);
		user.setEmail(email);
		admin = new Admins();
		admin.setPassword(password);
		admin.setEmail(email);
		mapper = new ObjectMapper();
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userAccountDeletionSuccessTest() throws Exception {
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(accountDeletionService.userAccountDeletion(anyString(), any(), anyString())).thenReturn(user);
		
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/user/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isAccepted(), content().string("Account deleted successfully"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userAccountDeletionThrowsPasswordNotMatchExceptionTest() throws Exception {
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(accountDeletionService.userAccountDeletion(anyString(), any(), anyString()))
			.thenThrow(new PasswordNotMatchException("Current Password Doesn't Match"));
		
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/user/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(
						status().isBadRequest(),
						jsonPath("$.status").value("400"),
						jsonPath("$.error").value("Bad Request"),
						jsonPath("$.message").value("Current Password Doesn't Match"),
						jsonPath("$.path").value("/auth/api/user/accountdeletion"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void userAccountDeletionFailTest() throws Exception {
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(accountDeletionService.userAccountDeletion(anyString(), any(), anyString())).thenReturn(null);
		
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/user/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isNotAcceptable(), content().string("Failed to delete account"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void userAccountDeletionRoleMisMatchTest() throws Exception {
			
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/user/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isForbidden());
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void adminAccountDeletionSuccessTest() throws Exception {
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(accountDeletionService.adminAccountDeletion(anyString(), any(), anyString())).thenReturn(admin);
		
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/admin/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isAccepted(), content().string("Account deleted successfully"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void adminAccountDeletionThrowsPasswordNotMatchExceptionTest() throws Exception {
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(accountDeletionService.adminAccountDeletion(anyString(), any(), anyString()))
			.thenThrow(new PasswordNotMatchException("Current Password Doesn't Match"));
		
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/admin/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(
						status().isBadRequest(),
						jsonPath("$.status").value("400"),
						jsonPath("$.error").value("Bad Request"),
						jsonPath("$.message").value("Current Password Doesn't Match"),
						jsonPath("$.path").value("/auth/api/admin/accountdeletion"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_ADMIN")
	void adminAccountDeletionFailTest() throws Exception {
		
		when(jwtService.getToken(any(HttpServletRequest.class))).thenReturn(token);
		when(jwtService.extractEmail(anyString())).thenReturn(email);
		when(accountDeletionService.adminAccountDeletion(anyString(), any(), anyString())).thenReturn(null);
		
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/admin/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isNotAcceptable(), content().string("Failed to delete account"));
		
	}
	
	@Test
	@WithMockUser(authorities = "ROLE_USER")
	void adminAccountDeletionRoleMisMatchTest() throws Exception {
			
		jsonRequest = mapper.writeValueAsString(user);
		
		mockMvc.perform(delete("/auth/api/admin/accountdeletion")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isForbidden());
		
	}
	
}

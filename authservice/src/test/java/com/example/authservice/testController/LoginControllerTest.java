package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.controller.LoginController;
import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.model.Users;
import com.example.authservice.service.AuthenticationService;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = LoginController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestInstance(Lifecycle.PER_CLASS)
class LoginControllerTest {
	
	@MockitoBean private AuthenticationService authService;
	@MockitoBean private JwtService jwtService;
	@MockitoBean private UsersService userService;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private Authentication authentication;
	
	@Autowired private MockMvc mockMvc;
	
	private Users user;
	private ObjectMapper mapper;
	private String userJson;
	private UserCache userCache;
	private String email;
	private String password;
	private AdminCache adminCache;
	
	@BeforeAll
	void init() {
		email = "dummy@gmail.com";
		password = "password";
		user = new Users();
		user.setEmail(email);
		user.setPassword(password);
		mapper = new ObjectMapper();
		userJson = mapper.writeValueAsString(user);
		userCache = new UserCache();
		userCache.setId(1L);
		userCache.setName("Test");
		adminCache = new AdminCache();
		adminCache.setId(1L);
		adminCache.setAdminName("Test");
	}
	
	@Test
	void userLoginSuccessTest() throws Exception {

		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_USER");
		UserDetails userDetails = new User(email, password, List.of(authority));
		
		when(authService.verify(any(Users.class))).thenReturn(authentication);
		when(authentication.isAuthenticated()).thenReturn(true);
		when(authentication.getPrincipal()).thenReturn(userDetails);
		when(userService.getUser(email)).thenReturn(userCache);
		when(jwtService.generateToken(anyString(), anyString(), anyLong(), anyString())).thenReturn("dummytoken");
		
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(userJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("dummytoken"))
				.andExpect(jsonPath("$.role").value("ROLE_USER"));
	}
	
	@Test
	void adminLoginSuccessTest() throws Exception {
		
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_ADMIN");
		UserDetails userDetails = new User(email, password, List.of(authority));
		
		when(authService.verify(any(Users.class))).thenReturn(authentication);
		when(authentication.isAuthenticated()).thenReturn(true);
		when(authentication.getPrincipal()).thenReturn(userDetails);
		when(userService.getAdmin(email)).thenReturn(adminCache);
		when(jwtService.generateToken(anyString(), anyString(), anyLong(), anyString())).thenReturn("dummytoken");
		
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(userJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("dummytoken"))
				.andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
	}
	
	@Test
	void loginThrowsBadCredentialsExceptionTest() throws Exception {
		
		when(authService.verify(any(Users.class))).thenThrow(BadCredentialsException.class);
		
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(userJson))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Incorrect Mail Id Or Password"));
	}
	
	@Test
	void loginFailTest() throws Exception {
		when(authService.verify(any(Users.class))).thenReturn(authentication);
		when(authentication.isAuthenticated()).thenReturn(false);
		
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(userJson))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"));
	}
	
	@Test
	void unexpectedRoleLoginTest() throws Exception {
		GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_UNEXPECTED");
		UserDetails userDetails = new User(email, password, List.of(authority));
		
		when(authService.verify(any(Users.class))).thenReturn(authentication);
		when(authentication.isAuthenticated()).thenReturn(true);
		when(authentication.getPrincipal()).thenReturn(userDetails);
		
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(userJson))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("ROLE_UNEXPECTED Is Not Authorized To Login"));
		
	}
	
}

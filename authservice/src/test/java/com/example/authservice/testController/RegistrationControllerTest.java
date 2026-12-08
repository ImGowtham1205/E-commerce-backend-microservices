package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.controller.RegistrationController;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.service.RegistrationService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = RegistrationController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestInstance(Lifecycle.PER_CLASS)
@TestPropertySource(properties = {"admin.secret=DGyAZaC+alLwknGNueJnScZ4QxYZQVpVuWBrLfWOcc8="})
class RegistrationControllerTest {
	
	@MockitoBean private RegistrationService registrationService;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean CacheManager cachemanager;
	
	@Autowired MockMvc mockMvc;
	
	private ObjectMapper mapper;
	private Users user;
	private Map<String,String> request;
	private String jsonRequest;
	private Admins admin;
	
	@BeforeAll
	void init() {
		mapper = new ObjectMapper();
		request = new HashMap<>();
		user = new Users();
		user.setEmail("test@gmail.com");
		user.setPhoneno("6987456321");
		admin = new Admins();
		admin.setEmail("test@gmail.com");
		admin.setPhoneno("6987456321");
	}
	
	@Test
	void roleMisMatchTest() throws Exception {
		
		request.put("role", "INVALID");
		jsonRequest = mapper.writeValueAsString(request);
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("Invalid role"));
	}
	
	@Test
	void userSuccesfullyRegisteredTest() throws Exception {
		
		request.put("role", "USER");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createUser(anyMap())).thenReturn(user);
		when(registrationService.existsMailForUser(anyString())).thenReturn(false);
		when(registrationService.existsPhoneNoForUser(anyString())).thenReturn(false);
		doNothing().when(registrationService).registerUser(any(Users.class));
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isCreated())
				.andExpect(content().string("User Account Created Successfully"));
	}
	
	@Test
	void userMailConflictTest() throws Exception {
		
		request.put("role", "USER");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createUser(anyMap())).thenReturn(user);
		when(registrationService.existsMailForUser(anyString())).thenReturn(true);
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isConflict())
				.andExpect(content().string("Email already exists"));
	}
	
	@Test
	void userPhoneNoConflictTest() throws Exception {
		
		request.put("role", "USER");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createUser(anyMap())).thenReturn(user);
		when(registrationService.existsMailForUser(anyString())).thenReturn(false);
		when(registrationService.existsPhoneNoForUser(anyString())).thenReturn(true);
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isConflict())
				.andExpect(content().string("Phone number already exists"));
		
	}
	
	@Test
	void adminSuccesfullyRegisteredTest() throws Exception {
		request.put("role", "ADMIN");
		request.put("adminkey", "DGyAZaC+alLwknGNueJnScZ4QxYZQVpVuWBrLfWOcc8=");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createAdmin(anyMap())).thenReturn(admin);
		when(registrationService.existsMailForAdmin(anyString())).thenReturn(false);
		when(registrationService.existsPhoneNoForAdmin(anyString())).thenReturn(false);
		doNothing().when(registrationService).registerAdmin(any(Admins.class));
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isCreated())
				.andExpect(content().string("Admin Account Created Successfully"));
	}
	
	@Test
	void adminMailConflictTest() throws Exception {
		
		request.put("role", "ADMIN");
		request.put("adminkey", "DGyAZaC+alLwknGNueJnScZ4QxYZQVpVuWBrLfWOcc8=");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createAdmin(anyMap())).thenReturn(admin);
		when(registrationService.existsMailForAdmin(anyString())).thenReturn(true);
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isConflict())
				.andExpect(content().string("Email already exists"));
	}
	
	@Test
	void adminPhoneNoConflictTest() throws Exception {
		
		request.put("role", "ADMIN");
		request.put("adminkey", "DGyAZaC+alLwknGNueJnScZ4QxYZQVpVuWBrLfWOcc8=");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createAdmin(anyMap())).thenReturn(admin);
		when(registrationService.existsMailForAdmin(anyString())).thenReturn(false);
		when(registrationService.existsPhoneNoForAdmin(anyString())).thenReturn(true);
		
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isConflict())
				.andExpect(content().string("Phone number already exists"));
	}
	
	@Test
	void adminSecretKeyMisMatchTest() throws Exception {
		request.put("role", "ADMIN");
		request.put("adminkey", "Invalid-key");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(registrationService.createAdmin(anyMap())).thenReturn(admin);
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpect(status().isUnauthorized())
				.andExpect(content().string("Invalid Admin Key , Cannot create admin account"));
	}
	
}

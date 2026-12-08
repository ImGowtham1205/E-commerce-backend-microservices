package com.example.authservice.testController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.authservice.controller.PasswordController;
import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.filter.JwtFilter;
import com.example.authservice.model.AdminPasswordResetOtp;
import com.example.authservice.model.Admins;
import com.example.authservice.model.PasswordResetOtp;
import com.example.authservice.model.Users;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.PasswordOtpService;
import com.example.authservice.service.PasswordService;
import com.example.authservice.service.UsersService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(value = PasswordController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestInstance(Lifecycle.PER_CLASS)
class ForgotAndResetPasswordControllerTest {
	
	@MockitoBean private PasswordService passwordService;
	@MockitoBean private JwtService jwtService;
	@MockitoBean private UsersService userService;
	@MockitoBean private PasswordOtpService passwordOtpService;
	@MockitoBean private JwtFilter jwtFilter;
	@MockitoBean private CacheManager cacheManager;
	@MockitoBean private PasswordEncoder encorder;
	
	@Autowired private MockMvc mockMvc;
	
	private ObjectMapper mapper;
	private Map<String,String> request;
	private String jsonRequest;
	private PasswordResetOtp pro;
	private AdminPasswordResetOtp apro;
	private Users user;
	private UserCache userCache;
	private AdminCache admincache;
	private Admins admin;
	
	@BeforeAll
	void init() {
		mapper = new ObjectMapper();
		request = new HashMap<>();
		user = new Users();
		user.setId(1L);
		admin = new Admins();
		admin.setId(1L);
		pro = new PasswordResetOtp();
		pro.setOtp("698745");
		pro.setUser(user);
		apro = new AdminPasswordResetOtp();
		apro.setOtp("654123");
		apro.setAdmin(admin);
		userCache = new UserCache();
		admincache = new AdminCache();
	}
	
	@Test
	void forgotPasswordSuccessMailSentTest() throws Exception {
		request.put("email", "test@gmail.com");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(passwordService.forgotPassword(anyString()))
			.thenReturn(ResponseEntity.status(HttpStatus.OK).body("Mail Sent Successfully"));
		
		mockMvc.perform(post("/auth/forgot-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Mail Sent Successfully"));
	}
	
	@Test
	void forgotPasswordFailMailSentTest() throws Exception {
		request.put("email", "test@gmail.com");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(passwordService.forgotPassword(anyString()))
			.thenReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Please Enter Your Registered Email"));
		
		mockMvc.perform(post("/auth/forgot-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isNotFound(), content().string("Please Enter Your Registered Email"));
	}
	
	@Test
	void resetPasswordSuccessTestForUser() throws Exception {
		request.put("otp", "698745");
		request.put("password", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(passwordOtpService.checkOtp(anyString())).thenReturn(pro);
		when(passwordService.changepassword(any(Users.class))).thenReturn(userCache);
		when(passwordOtpService.savePasswordOtp(any(PasswordResetOtp.class))).thenReturn(pro);
		
		mockMvc.perform(put("/auth/reset-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Password Reset Successfully"));
		
	}
	
	@Test
	void resetPasswordSuccessTestForAdmin() throws Exception {
		request.put("otp", "698745");
		request.put("password", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(passwordOtpService.checkOtp(anyString())).thenReturn(null);
		when(passwordOtpService.checkAdminOtp(anyString())).thenReturn(apro);
		when(passwordService.changepassword(any(Admins.class))).thenReturn(admincache);
		when(passwordOtpService.saveAdminPasswordOtp(any(AdminPasswordResetOtp.class))).thenReturn(apro);
		
		mockMvc.perform(put("/auth/reset-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isOk(), content().string("Password Reset Successfully"));
		
	}
	
	@Test
	void resetPasswordFailedTestForBothRoles() throws Exception {
		request.put("otp", "698745");
		request.put("password", "password");
		jsonRequest = mapper.writeValueAsString(request);
		
		when(passwordOtpService.checkOtp(anyString())).thenReturn(null);
		when(passwordOtpService.checkAdminOtp(anyString())).thenReturn(null);
		
		mockMvc.perform(put("/auth/reset-password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(jsonRequest))
				.andExpectAll(status().isNotFound(), content().string("Invalid Or Expiry OTP"));
		
	}
	
}

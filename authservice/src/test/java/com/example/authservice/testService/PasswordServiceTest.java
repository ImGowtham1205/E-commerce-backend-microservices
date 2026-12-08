package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.AdminRequest;
import com.example.authservice.dto.UserCache;
import com.example.authservice.dto.UserRequest;
import com.example.authservice.model.AdminPasswordResetOtp;
import com.example.authservice.model.Admins;
import com.example.authservice.model.PasswordResetOtp;
import com.example.authservice.model.Users;
import com.example.authservice.service.MailService;
import com.example.authservice.service.OtpGeneratorService;
import com.example.authservice.service.PasswordOtpService;
import com.example.authservice.service.PasswordService;
import com.example.authservice.service.PasswordServiceCache;
import com.example.authservice.service.UsersService;

@ExtendWith(MockitoExtension.class)
class PasswordServiceTest {
	
	@Mock private MailService mailService;
	@Mock private PasswordEncoder encorder;
	@Mock private UsersService userService;
	@Mock private PasswordOtpService passwordOtpService;
	@Mock private PasswordServiceCache passwordServiceCache;
	@Mock private OtpGeneratorService otpGeneratorService;
	@InjectMocks private PasswordService passwordService;
	
	private static UserCache userCache;
	private static AdminCache adminCache;
	private static Users user;
	private static Admins admin;
	private static String password;
	private static String email;
	private static PasswordResetOtp passwordOtp;
	private static String otp;
	private static long id;
	private static String name;
	private static AdminPasswordResetOtp adminPasswordResetOtp;
	
	@BeforeAll
	static void init() {
		password = "password";
		email = "dummy@gmail.com";
		otp = "365412";
		id = 1;
		name = "Test";
		
		userCache = new UserCache();
		adminCache = new AdminCache();
		
		user = new Users();
		user.setPassword(password);
		user.setEmail(email);
		user.setId(id);
		user.setName(name);
		
		admin = new Admins();
		admin.setPassword(password);
		admin.setEmail(email);
		admin.setId(id);
		admin.setAdminName(name);
		
		passwordOtp = new PasswordResetOtp();
		passwordOtp.setOtp(otp);
		
		adminPasswordResetOtp = new AdminPasswordResetOtp();
		adminPasswordResetOtp.setOtp(otp);
	}
	
	@Test
	void userChangePasswordTest() {
		when(passwordServiceCache.changepassword(any(Users.class))).thenReturn(userCache);
		passwordService.changepassword(user);
		verify(passwordServiceCache, times(1)).changepassword(any(Users.class));
	}

	@Test
	void adminChangePasswordTest() {
		when(passwordServiceCache.changepassword(any(Admins.class))).thenReturn(adminCache);
		passwordService.changepassword(admin);
		verify(passwordServiceCache, times(1)).changepassword(any(Admins.class));
	}
	
	@Test
	void userCheckPasswordSuccessTest() {
		when(encorder.matches(anyString(), anyString())).thenReturn(true);
		boolean result = passwordService.checkCurrentPassword(user, "password");
		assertTrue(result);
		verify(encorder, times(1)).matches(anyString(), anyString());
	}
	
	@Test
	void userCheckPasswordMisMatchTest() {
		when(encorder.matches(anyString(), anyString())).thenReturn(false);
		boolean result = passwordService.checkCurrentPassword(user, "password");
		assertFalse(result);
		verify(encorder, times(1)).matches(anyString(), anyString());
	}
	
	@Test
	void adminCheckPasswordSuccessTest() {
		when(encorder.matches(anyString(), anyString())).thenReturn(true);
		boolean result = passwordService.checkCurrentPassword(admin, "password");
		assertTrue(result);
		verify(encorder, times(1)).matches(anyString(), anyString());
	}
	
	@Test
	void adminCheckPasswordMisMatchTest() {
		when(encorder.matches(anyString(), anyString())).thenReturn(false);
		boolean result = passwordService.checkCurrentPassword(admin, "password");
		assertFalse(result);
		verify(encorder, times(1)).matches(anyString(), anyString());
	}
	
	@Test
	void userForgotPasswordSuccessMailSentWithExistingOtpTest() {
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(passwordOtpService.getUser(any(Users.class))).thenReturn(passwordOtp);
		when(passwordOtpService.savePasswordOtp(any(PasswordResetOtp.class))).thenReturn(passwordOtp);
		doNothing().when(mailService).forgotPasswordMail(any(UserRequest.class), anyString());
		
		ResponseEntity<String> response = passwordService.forgotPassword(email);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(passwordOtpService, times(1)).getUser(any(Users.class));
		verify(passwordOtpService, times(1)).savePasswordOtp(any(PasswordResetOtp.class));
		verify(mailService, times(1)).forgotPasswordMail(any(UserRequest.class), anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Mail Sent Successfully", response.getBody());
 	}
	
	@Test
	void userForgotPasswordSuccessMailSentWithGenerateNewOtpTest() {
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(passwordOtpService.getUser(any(Users.class))).thenReturn(null);
		when(otpGeneratorService.generateOtp()).thenReturn(otp);
		when(passwordOtpService.savePasswordOtp(any(PasswordResetOtp.class))).thenReturn(passwordOtp);
		doNothing().when(mailService).forgotPasswordMail(any(UserRequest.class), anyString());
		
		ResponseEntity<String> response = passwordService.forgotPassword(email);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(passwordOtpService, times(1)).getUser(any(Users.class));
		verify(otpGeneratorService, times(1)).generateOtp();
		verify(passwordOtpService, times(1)).savePasswordOtp(any(PasswordResetOtp.class));
		verify(mailService, times(1)).forgotPasswordMail(any(UserRequest.class), anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Mail Sent Successfully", response.getBody());
 	}
	
	@Test
	void forgotPasswordMailNotFoundFromDBTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		when(userService.getAdminEntity(anyString())).thenReturn(null);
		
		ResponseEntity<String> response = passwordService.forgotPassword(email);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals("Please Enter Your Registered Email", response.getBody());
	}
	
	@Test
	void adminForgotPasswordSuccessMailSentWithExistingOtpTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		when(userService.getAdminEntity(anyString())).thenReturn(admin);
		when(passwordOtpService.getAdmin(any(Admins.class))).thenReturn(adminPasswordResetOtp);
		when(passwordOtpService.saveAdminPasswordOtp(any(AdminPasswordResetOtp.class))).thenReturn(adminPasswordResetOtp);
		doNothing().when(mailService).forgotPasswordMail(any(AdminRequest.class), anyString());
		
		ResponseEntity<String> response = passwordService.forgotPassword(email);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(passwordOtpService, times(1)).getAdmin(any(Admins.class));
		verify(passwordOtpService, times(1)).saveAdminPasswordOtp(any(AdminPasswordResetOtp.class));
		verify(mailService, times(1)).forgotPasswordMail(any(AdminRequest.class), anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Mail Sent Successfully", response.getBody());
 	}
	
	@Test
	void adminForgotPasswordSuccessMailSentWithGenerateNewOtpTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		when(userService.getAdminEntity(anyString())).thenReturn(admin);
		when(passwordOtpService.getAdmin(any(Admins.class))).thenReturn(null);
		when(otpGeneratorService.generateOtp()).thenReturn(otp);
		when(passwordOtpService.saveAdminPasswordOtp(any(AdminPasswordResetOtp.class))).thenReturn(adminPasswordResetOtp);
		doNothing().when(mailService).forgotPasswordMail(any(AdminRequest.class), anyString());
		
		ResponseEntity<String> response = passwordService.forgotPassword(email);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(passwordOtpService, times(1)).getAdmin(any(Admins.class));
		verify(otpGeneratorService, times(1)).generateOtp();
		verify(passwordOtpService, times(1)).saveAdminPasswordOtp(any(AdminPasswordResetOtp.class));
		verify(mailService, times(1)).forgotPasswordMail(any(AdminRequest.class), anyString());
		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Mail Sent Successfully", response.getBody());
 	}
	
}

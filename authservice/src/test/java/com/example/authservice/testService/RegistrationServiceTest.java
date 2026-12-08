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

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.AdminRequest;
import com.example.authservice.dto.UserCache;
import com.example.authservice.dto.UserRequest;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.service.MailService;
import com.example.authservice.service.RegistrationService;
import com.example.authservice.service.UsersService;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {
	
	@Mock private UsersService userService;
	@Mock private MailService mailService;
	@Spy private PasswordEncoder encorder = new BCryptPasswordEncoder(10);
	@InjectMocks private RegistrationService registrationService;
	
	private Users user;
	private Admins admin;
	private UserCache userCache;
	private AdminCache adminCache;
	private String email;
	private long id;
	private String name;
	private String phoneNo;
	private String address;
	private String password;
	
	private static Map<String,String> req;
	
	@BeforeEach
	void init() {
		
		email = "dummy@gmail.com";
		id = 1;
		name = "Test";
		phoneNo = "9874565456";
		address = "dummyAddress";
		password = "password";
		
		user = new Users();
		user.setId(id);
		user.setName(name);
		user.setEmail(email);
		user.setPhoneno(phoneNo);
		user.setAddress(address);
		user.setPassword(password);
		
		admin = new Admins();
		admin.setId(id);
		admin.setEmail(email);
		admin.setAdminName(name);
		admin.setPhoneno(phoneNo);
		admin.setPassword(password);
		
		userCache = new UserCache();
		userCache.setId(id);
		userCache.setName(name);
		userCache.setEmail(email);
		userCache.setPhoneno(phoneNo);
		userCache.setAddress(address);
		userCache.setPassword(password);
		
		adminCache = new AdminCache();
		adminCache.setId(id);
		adminCache.setAdminName(name);
		adminCache.setEmail(email);
		adminCache.setPhoneno(phoneNo);
		adminCache.setPassword(password);
		
		req = new HashMap<>();
		req.put("name", name);
		req.put("email", email);
		req.put("phoneno", phoneNo);
		req.put("address", address);
		req.put("password", password);
		
	}
	
	@Test
	void registerUserTest() {
		when(userService.saveUser(any(Users.class))).thenReturn(user);
		doNothing().when(mailService).accountCreationMail(any(UserRequest.class));
		
		registrationService.registerUser(user);
		verify(userService, times(1)).saveUser(any(Users.class));
		verify(mailService, times(1)).accountCreationMail(any(UserRequest.class));
		
	}
	
	@Test
	void registerAdminTest() {
		when(userService.saveAdmin(any(Admins.class))).thenReturn(admin);
		doNothing().when(mailService).accountCreationMail(any(AdminRequest.class));
		
		registrationService.registerAdmin(admin);
		verify(userService, times(1)).saveAdmin(any(Admins.class));
		verify(mailService, times(1)).accountCreationMail(any(AdminRequest.class));
		
	}
	
	@Test
	void existsMailForUserReturnTrueTest() {
		when(userService.getUser(anyString())).thenReturn(userCache);
		boolean result = registrationService.existsMailForUser(email);
		assertTrue(result);
		verify(userService, times(1)).getUser(anyString());
	}
	
	@Test
	void existsMailForUserReturnFalseTest() {
		when(userService.getUser(anyString())).thenReturn(null);
		boolean result = registrationService.existsMailForUser(email);
		assertFalse(result);
		verify(userService, times(1)).getUser(anyString());
	}
	
	@Test
	void existsMailForAdminReturnTrueTest() {
		when(userService.getAdmin(anyString())).thenReturn(adminCache);
		boolean result = registrationService.existsMailForAdmin(email);
		assertTrue(result);
		verify(userService, times(1)).getAdmin(anyString());
	}
	
	@Test
	void existsMailForAdminReturnFalseTest() {
		when(userService.getAdmin(anyString())).thenReturn(null);
		boolean result = registrationService.existsMailForAdmin(email);
		assertFalse(result);
		verify(userService, times(1)).getAdmin(anyString());
	}
	
	@Test
	void existsPhoneNoForUserReturnTrueTest() {
		when(userService.getUserByPhoneNo(anyString())).thenReturn(userCache);
		boolean result = registrationService.existsPhoneNoForUser(phoneNo);
		assertTrue(result);
		verify(userService, times(1)).getUserByPhoneNo(anyString());
	}
	
	@Test
	void existsPhoneNoForUserReturnFalseTest() {
		when(userService.getUserByPhoneNo(anyString())).thenReturn(null);
		boolean result = registrationService.existsPhoneNoForUser(phoneNo);
		assertFalse(result);
		verify(userService, times(1)).getUserByPhoneNo(anyString());
	}
	
	@Test
	void existsPhoneNoForAdminReturnTrueTest() {
		when(userService.getAdminByPhoneNo(anyString())).thenReturn(adminCache);
		boolean result = registrationService.existsPhoneNoForAdmin(phoneNo);
		assertTrue(result);
		verify(userService, times(1)).getAdminByPhoneNo(anyString());
	}
	
	@Test
	void existsPhoneNoForAdminReturnFalseTest() {
		when(userService.getAdminByPhoneNo(anyString())).thenReturn(null);
		boolean result = registrationService.existsPhoneNoForAdmin(phoneNo);
		assertFalse(result);
		verify(userService, times(1)).getAdminByPhoneNo(anyString());
	}
	
	@Test
	void createUserTest() {
		req.put("role", "USER");
		Users newUser = registrationService.createUser(req);
		assertEquals(user.getEmail(), newUser.getEmail());
		assertEquals(user.getName(), newUser.getName());
		assertEquals(user.getPhoneno(), newUser.getPhoneno());
		assertEquals(user.getAddress(), newUser.getAddress());
		assertFalse(newUser.isProfileCompleted());
		assertTrue(encorder.matches(password, newUser.getPassword()));
		assertEquals("USER", newUser.getRole());
	}
	
	@Test
	void createAdminTest() {
		req.put("role", "ADMIN");
		Admins newAdmin = registrationService.createAdmin(req);
		assertEquals(admin.getAdminName(), newAdmin.getAdminName());
		assertEquals(admin.getEmail(), newAdmin.getEmail());
		assertEquals(admin.getPhoneno(), newAdmin.getPhoneno());
		assertEquals("ADMIN", newAdmin.getRole());
		assertTrue(encorder.matches(password, newAdmin.getPassword()));
	}
	
}

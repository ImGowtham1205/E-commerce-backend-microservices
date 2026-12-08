package com.example.authservice.testService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.service.PasswordServiceCache;
import com.example.authservice.service.UsersService;
import com.example.authservice.service.UsersServiceCache;

@ExtendWith(MockitoExtension.class)
class PasswordServiceCacheTest {
	
	@Mock private UsersService userService;
    @Mock private UsersServiceCache userServiceCache;
	@InjectMocks private PasswordServiceCache passwordServiceCache;
    
	private UserCache userCache;
	private AdminCache adminCache;
	private Users user;
	private Admins admin;
	
	@BeforeEach
	void init() {
		userCache = new UserCache();
		adminCache = new AdminCache();
		user = new Users();
		admin = new Admins();
	}
	
	@Test
	void userChangePasswordCacheTest() {
		when(userService.saveUser(any(Users.class))).thenReturn(user);
		when(userServiceCache.userCache(any(Users.class))).thenReturn(userCache);
		
		passwordServiceCache.changepassword(user);
		verify(userService,  times(1)).saveUser(any(Users.class));
		verify(userServiceCache, times(1)).userCache(any(Users.class));
	}
	
	@Test
	void adminChangePasswordCacheTest() {
		when(userService.saveAdmin(any(Admins.class))).thenReturn(admin);
		when(userServiceCache.adminCache(any(Admins.class))).thenReturn(adminCache);
		
		passwordServiceCache.changepassword(admin);
		verify(userService, times(1)).saveAdmin(any(Admins.class));
		verify(userServiceCache, times(1)).adminCache(any(Admins.class));
	}
	
}

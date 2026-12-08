package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.example.authservice.exception.EmailNotExistsException;
import com.example.authservice.exception.PasswordNotMatchException;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.service.AccountDeletionService;
import com.example.authservice.service.AccountEvents;
import com.example.authservice.service.BlackListTokenService;
import com.example.authservice.service.PasswordService;
import com.example.authservice.service.UsersService;

@ExtendWith(MockitoExtension.class)
class AccountDeletionServiceTest {
	
	@Mock private UsersService userService;
	@Mock private PasswordService passwordService;
	@Mock private BlackListTokenService blackListTokenService;
	@Mock private ApplicationEventPublisher eventPublisher;
	@InjectMocks private AccountDeletionService accountDeletionService;
	
	private static Users user;
	private static String password;
	private static String email;
	private static String token;
	private static long id;
	private static String name;
	private static Admins admin;
	
	@BeforeAll
	static void init() {
		id = 1;
		password = "password";
		email = "dummy@gmail.com";
		token = "dummyToken";
		name = "Test";
		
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
	}
	
	@Test
	void userAccountDeletionThrowsEmailNotExistsExceptionTest() {
		when(userService.getUserEntity(anyString())).thenReturn(null);
		assertThrows(EmailNotExistsException.class, () -> accountDeletionService.userAccountDeletion(email, password, token));
		verify(userService, times(1)).getUserEntity(anyString());
	}
	
	@Test
	void userAccountDeletionThrowsPasswordNotMatchExceptionTest() {
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(passwordService.checkCurrentPassword(any(Users.class), anyString())).thenReturn(false);
		assertThrows(PasswordNotMatchException.class, () -> accountDeletionService.userAccountDeletion(email, password, token));
		verify(userService, times(1)).getUserEntity(anyString());
		verify(passwordService, times(1)).checkCurrentPassword(any(Users.class), anyString());
	}
	
	@Test
	void userAccountDeletionSuccessTest() {
		when(userService.getUserEntity(anyString())).thenReturn(user);
		when(passwordService.checkCurrentPassword(any(Users.class), anyString())).thenReturn(true);
		when(userService.deleteByUserEmail(anyString())).thenReturn(user);
		when(blackListTokenService.blackListToken(anyString())).thenReturn(true);
		ArgumentCaptor<AccountEvents.UserDeleted> captor = ArgumentCaptor.forClass(AccountEvents.UserDeleted.class);
		
		accountDeletionService.userAccountDeletion(email, password, token);
		verify(userService, times(1)).getUserEntity(anyString());
		verify(passwordService, times(1)).checkCurrentPassword(any(Users.class), anyString());
		verify(userService , times(1)).deleteByUserEmail(anyString());
		verify(blackListTokenService, times(1)).blackListToken(anyString());
		verify(eventPublisher, times(1)).publishEvent(captor.capture());
	}
	
	@Test
	void adminAccountDeletionThrowsEmailNotExistsExceptionTest() {
		when(userService.getAdminEntity(anyString())).thenReturn(null);
		assertThrows(EmailNotExistsException.class, () -> accountDeletionService.adminAccountDeletion(email, password, token));
		verify(userService, times(1)).getAdminEntity(anyString());
	}
	
	@Test
	void adminAccountDeletionThrowsPasswordNotMatchExceptionTest() {
		when(userService.getAdminEntity(anyString())).thenReturn(admin);
		when(passwordService.checkCurrentPassword(any(Admins.class), anyString())).thenReturn(false);
		assertThrows(PasswordNotMatchException.class, () -> accountDeletionService.adminAccountDeletion(email, password, token));
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(passwordService, times(1)).checkCurrentPassword(any(Admins.class), anyString());
	}
	
	@Test
	void adminAccountDeletionSuccessTest() {
		when(userService.getAdminEntity(anyString())).thenReturn(admin);
		when(passwordService.checkCurrentPassword(any(Admins.class), anyString())).thenReturn(true);
		when(userService.deleteByAdminEmail(anyString())).thenReturn(admin);
		when(blackListTokenService.blackListToken(anyString())).thenReturn(true);
		ArgumentCaptor<AccountEvents.AdminDeleted> captor = ArgumentCaptor.forClass(AccountEvents.AdminDeleted.class);
		
		accountDeletionService.adminAccountDeletion(email, password, token);
		verify(userService, times(1)).getAdminEntity(anyString());
		verify(passwordService, times(1)).checkCurrentPassword(any(Admins.class), anyString());
		verify(blackListTokenService, times(1)).blackListToken(anyString());
		verify(eventPublisher, times(1)).publishEvent(captor.capture());
	}
	
}

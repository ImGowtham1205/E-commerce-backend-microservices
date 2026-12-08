package com.example.authservice.testService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.example.authservice.model.Users;
import com.example.authservice.service.AuthenticationService;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
	
	@Mock private AuthenticationManager manager;
	@InjectMocks private AuthenticationService authenticationService;
	
	private Users user;
	
	@BeforeEach
	void init() {
		user = new Users();
		user.setEmail("test@gmail.com");
		user.setPassword("dummypassword");
	}
	
	@Test
	void authenticationSuccessTest() {
		Authentication authentication = mock(Authentication.class);
		when(manager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
		
		authenticationService.verify(user);
		verify(manager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
	}
	
	@Test
	void authenticationThrowsBadCredentialsExceptionTest() {
		when(manager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
			.thenThrow(new BadCredentialsException("Bad Credentials"));
		
		assertThrows(BadCredentialsException.class, () -> authenticationService.verify(user));
		
		verify(manager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
	}
	
}

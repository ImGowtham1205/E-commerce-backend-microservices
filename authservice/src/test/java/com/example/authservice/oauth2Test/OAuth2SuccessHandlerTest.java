package com.example.authservice.oauth2Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.oauth.OAuth2SuccessHandler;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class OAuth2SuccessHandlerTest {
	
	@Mock private JwtService jwtService;
	@Mock private UsersService userService;
	@Mock private HttpServletRequest request; 
	@Mock private HttpServletResponse response;
	@Mock private Authentication authentication;
	@Mock private OAuth2User OAuth2User;
	@InjectMocks private OAuth2SuccessHandler successHandler;
	
	@Test
	void OAuth2SuccessHandlerTestForUser() throws IOException, ServletException{
		UserCache user = new UserCache();
		user = new UserCache();
		user.setRole("USER");
		user.setId(1L);
		user.setName("Test");
		
		when(authentication.getPrincipal()).thenReturn((OAuth2User) OAuth2User);
		when(OAuth2User.getAttribute("email")).thenReturn("dummy@gmail.com");
		when(userService.getUser(anyString())).thenReturn(user);
		when(jwtService.generateToken("dummy@gmail.com", "ROLE_USER", 1L, "Test"))
			.thenReturn("dummy.token+value");
		
		successHandler.onAuthenticationSuccess(request, response, authentication);
		verify(response , times(1)).sendRedirect(
				"http://localhost:5173/oauth-success?token=dummy.token%2Bvalue&role=ROLE_USER");
	}
	
	@Test
	void OAuth2SuccessHandlerTestForAdmin() throws IOException, ServletException{
		AdminCache admin = new AdminCache();
		admin = new AdminCache();
		admin.setRole("ADMIN");
		admin.setId(1L);
		admin.setAdminName("Test");
				
		when(authentication.getPrincipal()).thenReturn((OAuth2User) OAuth2User);
		when(OAuth2User.getAttribute("email")).thenReturn("dummy@gmail.com");
		when(userService.getUser(anyString())).thenReturn(null);
		when(userService.getAdmin(anyString())).thenReturn(admin);
		when(jwtService.generateToken("dummy@gmail.com", "ROLE_ADMIN", 1L, "Test"))
			.thenReturn("dummy.token+value");
		
		successHandler.onAuthenticationSuccess(request, response, authentication);
		verify(response , times(1)).sendRedirect(
				"http://localhost:5173/oauth-success?token=dummy.token%2Bvalue&role=ROLE_ADMIN");
	}
	
}

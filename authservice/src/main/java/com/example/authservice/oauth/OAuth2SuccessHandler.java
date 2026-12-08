package com.example.authservice.oauth;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler{

	private final JwtService jwtService;
	private final UsersService userService;
	
	private static final String FRONTEND_URL = "http://localhost:5173";
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		String email = oAuth2User.getAttribute("email");
		UserCache user = userService.getUser(email);
		String role = "ROLE_";
		long id = 0;
		String name = "";
		
		if(user == null) {
			AdminCache admin = userService.getAdmin(email);
			role += admin.getRole().toUpperCase();
			id = admin.getId();
			name = admin.getAdminName();
		}
		else {
			role += user.getRole().toUpperCase();
			id = user.getId();
			name = user.getName();
		}
		
		String token = jwtService.generateToken(email, role ,id, name);
		String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
		
		log.info("OAuth2 authentication successful for email: {}. Redirecting to frontend with token and role.", email);
		response.sendRedirect(FRONTEND_URL + "/oauth-success?token=" + encodedToken + "&role=" + role);	
	}
}

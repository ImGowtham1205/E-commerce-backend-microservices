package com.example.authservice.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.model.Users;
import com.example.authservice.service.AuthenticationService;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
@Slf4j
public class LoginController {

	private final AuthenticationService authService;
	private final JwtService jwtService;
	private final UsersService userService;
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Users user) throws AuthenticationException {
		
		Authentication auth = authService.verify(user);
		if (auth.isAuthenticated()) {
			UserDetails userdetails = (UserDetails) auth.getPrincipal();
			String email = user.getEmail();
			String role = userdetails.getAuthorities().iterator().next().getAuthority();
			
			long userid = 0;
			String name = "";
			if("ROLE_USER".equals(role)) {
				UserCache dbuser = userService.getUser(email);
				userid = dbuser.getId();
				name = dbuser.getName();
			}
			
			else if("ROLE_ADMIN".equals(role)) {
				AdminCache dbuser = userService.getAdmin(email);
				userid = dbuser.getId();
				name = dbuser.getAdminName();
			}	
			
			else {
				log.warn(role + " is not authorized to login");
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("message", role + " Is Not Authorized To Login"));
			}
				
			String token = jwtService.generateToken(email, role, userid, name);
			
			log.info("User logged in successfully with email and role: " + email + " , " + role);
			return ResponseEntity.ok(Map.of("token", token, "role", role));
		}
		
		log.warn("Authentication failed for user : {}", user.getEmail());
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("message", "Invalid email or password"));
	}
}

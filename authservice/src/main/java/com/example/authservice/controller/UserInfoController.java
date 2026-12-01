package com.example.authservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.authservice.dto.AdminCache;
import com.example.authservice.dto.UserCache;
import com.example.authservice.service.JwtService;
import com.example.authservice.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
@Slf4j
public class UserInfoController {
	
	private final JwtService jwtService;
	private final UsersService userService;
	
	@GetMapping("/api/user/userinfo")
	public ResponseEntity<UserCache> userInfo(HttpServletRequest request) {
		String token = jwtService.getToken(request);
		String email = jwtService.extractEmail(token);
		log.info("Request sent To service Layer for fetching user info for email: {}", email);
		UserCache user = userService.getUser(email);
		return ResponseEntity.status(HttpStatus.OK).body(user);
	}
	
	@GetMapping("/api/admin/admininfo")
	public ResponseEntity<AdminCache> adminInfo(HttpServletRequest request) {
		String token = jwtService.getToken(request);
		String email = jwtService.extractEmail(token);
		log.info("Request sent To service Layer for fetching admin info for email: {}", email);
		AdminCache admin = userService.getAdmin(email);
		return ResponseEntity.status(HttpStatus.OK).body(admin);
	}
	
	@GetMapping("/api/user/{userId}")
	public ResponseEntity<UserCache> findUserById(@PathVariable long userId){
		UserCache user = userService.getUserById(userId);
		return ResponseEntity.status(HttpStatus.OK).body(user);
	}
	
}

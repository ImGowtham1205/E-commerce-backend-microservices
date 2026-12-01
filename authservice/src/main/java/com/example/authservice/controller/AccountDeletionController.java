package com.example.authservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;
import com.example.authservice.service.AccountDeletionService;
import com.example.authservice.service.JwtService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
@Slf4j
public class AccountDeletionController {

	private final JwtService jwtService;
	private final AccountDeletionService accountDeletionService;

	@DeleteMapping("/api/user/accountdeletion")
	public ResponseEntity<String> userAccountDelete(HttpServletRequest request, @RequestBody Users user) {
		
		String password = user.getPassword();
		String token = jwtService.getToken(request);
		String email = jwtService.extractEmail(token);
		
		log.info("Request sent to service layer for to deleting User account deletion: " + email);
		Users deletedUser = accountDeletionService.userAccountDeletion(email, password, token);
		String response = deletedUser != null ? "Account deleted successfully" : "Failed to delete account";
		int status = deletedUser != null ? 202 : 406;
		return ResponseEntity.status(status).body(response);
	}

	@DeleteMapping("/api/admin/accountdeletion")
	public ResponseEntity<String> adminAccountDelete(HttpServletRequest request, @RequestBody Admins admin) {
		String password = admin.getPassword();
		String token = jwtService.getToken(request);
		String email = jwtService.extractEmail(token);
		
		log.info("Request sent to service layer for to deleting Admin account deletion: " + email);
		Admins deletedAdmin = accountDeletionService.adminAccountDeletion(email, password, token);
		String response = deletedAdmin != null ? "Account deleted successfully" : "Failed to delete account";
		int status = deletedAdmin != null ? 202 : 406;
		return ResponseEntity.status(status).body(response);
	}
}

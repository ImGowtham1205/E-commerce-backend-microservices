package com.example.authservice.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.authservice.dto.AdminRequest;
import com.example.authservice.dto.UserRequest;
import com.example.authservice.exception.EmailNotExistsException;
import com.example.authservice.exception.PasswordNotMatchException;
import com.example.authservice.model.Admins;
import com.example.authservice.model.Users;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class AccountDeletionService {

	private final UsersService userService;
	private final PasswordService passwordService;
	private final BlackListTokenService blackListTokenService;
	private final ApplicationEventPublisher eventPublisher;
	
	@Transactional
	public Users userAccountDeletion(String email, String password, String token) {
		Users user = userService.getUserEntity(email);
		if (user == null) {
			log.warn("User with email {} does not exist", email);
			throw new EmailNotExistsException("User not found with email: " + email);
		}
			
		if (passwordService.checkCurrentPassword(user, password)) {
			Users deletedUser = userService.deleteByUserEmail(email);
			blackListTokenService.blackListToken(token);
			eventPublisher.publishEvent(new AccountEvents.UserDeleted(new UserRequest(user.getId(), email, user.getName())));
			return deletedUser;
			
		} 
		throw new PasswordNotMatchException("Current Password Doesn't Match");	
	}

	@Transactional
	public Admins adminAccountDeletion(String email, String password, String token) {
		Admins admin = userService.getAdminEntity(email);
		if (admin == null) {
			log.warn("Admin with email {} does not exist", email);
			throw new EmailNotExistsException("Admin not found with email: " + email);
		}

		if (passwordService.checkCurrentPassword(admin, password)) {
			Admins deletedAdmin = userService.deleteByAdminEmail(email);
			blackListTokenService.blackListToken(token);
			eventPublisher.publishEvent(new AccountEvents.AdminDeleted(new AdminRequest(admin.getId(), email, admin.getAdminName())));
			return deletedAdmin;
			
		} else
			throw new PasswordNotMatchException("Current Password Doesn't Match");
	}
}

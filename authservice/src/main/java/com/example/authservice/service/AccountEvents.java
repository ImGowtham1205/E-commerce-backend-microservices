package com.example.authservice.service;

import com.example.authservice.dto.AdminRequest;
import com.example.authservice.dto.UserRequest;

public class AccountEvents {
	
	private AccountEvents() {}

	public record UserDeleted(UserRequest user) {}

	public record AdminDeleted(AdminRequest admin) {}
	
}

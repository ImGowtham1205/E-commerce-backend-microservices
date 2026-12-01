package com.example.MailService.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminForgotPasswordRequest {
	
	private String otp;
	private AdminRequest admin;
	
}

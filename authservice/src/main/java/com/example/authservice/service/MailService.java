package com.example.authservice.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.authservice.dto.AdminForgotPasswordRequest;
import com.example.authservice.dto.AdminRequest;
import com.example.authservice.dto.UserForgotPasswordRequest;
import com.example.authservice.dto.UserRequest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class MailService {
	
	private final KafkaTemplate<Long, Object> kafkaTemplate;
		
	public void accountCreationMail(UserRequest user) {
		send("user.created", user.getId(), user, "User Created", user.getEmail());
	}
	
	public void accountCreationMail(AdminRequest admin) {
		send("admin.created", admin.getId(), admin, "Admin Created", admin.getEmail());
	}
	
	public void forgotPasswordMail(UserRequest user, String otp) {
		UserForgotPasswordRequest userForgotPasswordRequest = new UserForgotPasswordRequest(user,otp);
	    send("user.forgot-password", user.getId(), userForgotPasswordRequest, "User Forgot Password", user.getEmail());
	}
	
	public void forgotPasswordMail(AdminRequest admin,String otp) {
		AdminForgotPasswordRequest adminForgotPasswordRequest = new AdminForgotPasswordRequest(admin,otp);
		send("admin.forgot-password", admin.getId(), adminForgotPasswordRequest, "Admin Forgot Password", admin.getEmail());
	}
	
	public void userAccountDeletionMail(UserRequest user) {
		send("user.deleted", user.getId(), user, "User Deleted", user.getEmail());
	}
	
	public void adminAccountDeletionMail(AdminRequest admin) {
		send("admin.deleted", admin.getId(), admin, "Admin Deleted", admin.getEmail());
	}
	
	private void send(String topic, Long key, Object payload, String eventName, String email) {
	    kafkaTemplate.send(topic, key, payload).whenComplete((result, ex) -> {
	        if (ex != null)
	            log.error("Failed to send {} event for email: {} - {}", eventName, email, ex.getMessage());
	        else
	            log.info("{} event delivered for email: {} partition: {}",
	                     eventName, email, result.getRecordMetadata().partition());
	    });
	}
	
}
package com.example.MailService.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
public class PaymentVerificationFailedRequest {
	private long userId;
	private String email;
	private String name;
	private String razorpayOrderId;
	private String razorpayPaymentId;
	private double price;
}

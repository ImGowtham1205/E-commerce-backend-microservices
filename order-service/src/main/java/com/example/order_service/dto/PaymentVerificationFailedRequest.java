package com.example.order_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PaymentVerificationFailedRequest {
	private long userId;
	private String email;
	private String name;
	private String razorpayOrderId;
	private String razorpayPaymentId;
	private double price;
}

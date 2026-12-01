package com.example.order_service.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class OrderRequest {
	
	private String email;
	private String userName;
	private long orderId;
	private LocalDate orderDate;
	private long productPrice;
	private String address;
	private String productName;
	
}

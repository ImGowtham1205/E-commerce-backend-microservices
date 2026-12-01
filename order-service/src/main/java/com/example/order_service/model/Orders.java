package com.example.order_service.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "orders", 
		uniqueConstraints = @UniqueConstraint(columnNames = {"paymentId","refundId","razorpayOrderId"}),
		indexes = { @Index(name = "idx_razorpayOrderId" , columnList = "razorpayOrderId")}
)
@Getter
@Setter
public class Orders implements Serializable {

	private static final long serialVersionUID = -7335019318244426770L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long orderId;
	private long productId;
	private LocalDate orderDate;
	private LocalTime orderTime;
	private String payment_Status;
	private String order_Status = "NOT DELIVERED";
	private long userId;
	private String paymentMethod;
	private String paymentId;
	private String refundId;
	private String refundStatus;
	private String razorpayOrderId;
}
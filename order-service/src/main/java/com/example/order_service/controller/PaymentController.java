package com.example.order_service.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.order_service.jwt.JwtService;
import com.example.order_service.service.PaymentService;
import com.razorpay.RazorpayException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@Slf4j
public class PaymentController {
	
	private final PaymentService paymentService;
	private final JwtService jwtService;	
    @PostMapping("/api/user/create")
    public ResponseEntity<Map<String, String>> createOrder(@RequestBody Map<String,Object> data
    		, HttpServletRequest request) throws RazorpayException  {
    	
    	long productId = Long.parseLong(data.get("productid").toString());
    	String token = jwtService.getToken(request);
    	String email = jwtService.extractEmail(token);
    	long userId = jwtService.extractUserId(token);
    	
    	log.info("Request sent to service layer for to capture amount for razorpay order for user: " + email);
    	Map<String, String> orderInfo = paymentService.createOrder(productId, email, userId);
    	var statusCode = orderInfo.containsKey("Message") ? HttpStatus.INTERNAL_SERVER_ERROR : HttpStatus.OK;
    	return ResponseEntity.status(statusCode).body(orderInfo);
    }

    @PostMapping("/api/user/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody Map<String,String> data, HttpServletRequest request) { 
    	String token = jwtService.getToken(request);
    	String email = jwtService.extractEmail(token);
    	data.put("email", email);
    	data.put("token", token);
    	
    	log.info("Request sent to service layer for to Verify amount for razorpay order with payment ID: " 
    			+ data.get("razorpay_payment_id") + " for user: " + email);
    	
        return paymentService.verifyPayment(data);
    }
    
}

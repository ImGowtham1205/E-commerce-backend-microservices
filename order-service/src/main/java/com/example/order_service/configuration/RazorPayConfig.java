package com.example.order_service.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Configuration
public class RazorPayConfig {
	
	@Bean
    RazorpayClient razorpayClient(
            @Value("${razorpay.client.id}") String clientId,
            @Value("${razorpay.client.secret}") String clientSecret) throws RazorpayException {
        return new RazorpayClient(clientId, clientSecret);
    }
	
}

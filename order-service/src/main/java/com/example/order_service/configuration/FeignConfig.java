package com.example.order_service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;

public class FeignConfig {

	@Bean
	RequestInterceptor requestInterceptor() {
		return requestTemplate -> {
		       var req = RequestContextHolder.getRequestAttributes();
		       
		       if(req instanceof ServletRequestAttributes sra) {
		    	   String authHeader = sra.getRequest().getHeader("Authorization");
		    	   if(authHeader != null && !requestTemplate.headers().containsKey("Authorization"))
		    		   requestTemplate.header("Authorization", authHeader);
		       }
		    };
	}
}

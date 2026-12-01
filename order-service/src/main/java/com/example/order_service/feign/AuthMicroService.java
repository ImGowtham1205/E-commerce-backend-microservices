package com.example.order_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.order_service.configuration.FeignConfig;
import com.example.order_service.dto.UserCache;

@FeignClient(name = "AUTHSERVICE", configuration = FeignConfig.class)
public interface AuthMicroService {
	
	@GetMapping("/auth/api/user/userinfo")
	public UserCache userInfo();
	
}

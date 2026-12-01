package com.example.authservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.authservice.model.BlackListedToken;

public interface BlackListTokenRepo extends JpaRepository<BlackListedToken, Long> {
	boolean existsByToken(String token);
}

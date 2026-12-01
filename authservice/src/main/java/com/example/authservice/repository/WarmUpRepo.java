package com.example.authservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.authservice.model.WarmUp;


@Repository
public interface WarmUpRepo extends JpaRepository<WarmUp, Long>{
	
	WarmUp findByEmail(String email);
	
}

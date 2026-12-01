package com.example.product_service.exception;

public class CategoryNotFoundException extends RuntimeException{

	private static final long serialVersionUID = -6908353562805433279L;
	
	public CategoryNotFoundException(String msg) {
		super(msg);
	}
	
}

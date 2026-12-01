package com.example.product_service.exception;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class ExceptionHandlers {

	@ExceptionHandler(IOException.class)
	public ResponseEntity<ErrorResponse> imageUploadExceptionHandling(IOException ex, HttpServletRequest request){
		log.error("Image upload exception occurred");
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Failed To Upload Product Image : " + ex.getMessage(), request);
	}
	
	@ExceptionHandler(ProductNotFoundException.class)
	public ResponseEntity<ErrorResponse> productNotFoundExceptionHandling(ProductNotFoundException ex, HttpServletRequest request){
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}
	
	@ExceptionHandler(CartRecordDeletionException.class)
	public ResponseEntity<ErrorResponse> CartRecordDeletionExceptionHandler(CartRecordDeletionException ex, HttpServletRequest request) {
		return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request);
	}

	@ExceptionHandler(CommentRecordDeletionException.class)
	public ResponseEntity<ErrorResponse> CommentRecordDeletionExceptionHandler(CommentRecordDeletionException ex, HttpServletRequest request) {
		return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request);
	}
	
	@ExceptionHandler(CategoryNotFoundException.class)
	public ResponseEntity<ErrorResponse> CategoryNotFounfExceptionHandler(CategoryNotFoundException ex, HttpServletRequest request) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}
	
	@ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
		log.error("Something went wrong: " + ex.getMessage());
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong: Try again later", request);
    }
	
	private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest request) {
		ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
				request.getRequestURI());
		return ResponseEntity.status(status).body(body);
	}
	
}

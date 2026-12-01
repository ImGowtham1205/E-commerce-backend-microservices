package com.example.order_service.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.razorpay.RazorpayException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class ExceptionHandlers {

	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<ErrorResponse> orderNotFoundExceptionHandler(OrderNotFoundException ex, HttpServletRequest request){
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}
	
	@ExceptionHandler(OrderAlreadyCancelledException.class)
	public ResponseEntity<ErrorResponse> OrderAlreadyCancelledExceptionHandler(OrderAlreadyCancelledException ex, HttpServletRequest request){
		return build(HttpStatus.CONFLICT, ex.getMessage(), request);
	}
	
	@ExceptionHandler(PaymentNotCapturedException.class)
	public ResponseEntity<ErrorResponse> PaymentNotCapturedExceptionHandler(PaymentNotCapturedException ex, HttpServletRequest request){
		return build(HttpStatus.PAYMENT_REQUIRED, ex.getMessage(), request);
	}
	
	@ExceptionHandler(PaymentMisMatchException.class)
	public ResponseEntity<ErrorResponse> PaymentMisMatchExceptionHandler(PaymentMisMatchException ex, HttpServletRequest request){
		return build(HttpStatus.PAYMENT_REQUIRED, ex.getMessage(), request);
	}
	
	@ExceptionHandler(RazorpayException.class)
    public ResponseEntity<ErrorResponse> handleRazorpay(RazorpayException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_GATEWAY, ex.getMessage(), request);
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

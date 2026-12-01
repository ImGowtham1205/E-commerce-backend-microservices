package com.example.authservice.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class ExceptionHandlers {

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorResponse> loginExceptionHandler(HttpServletRequest request) {
		return build(HttpStatus.UNAUTHORIZED, "Incorrect Mail Id Or Password", request);
	}

	@ExceptionHandler(PhoneNumberAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> userPhonenoExceptionHandler(PhoneNumberAlreadyExistsException ex, HttpServletRequest request) {
		return build(HttpStatus.CONFLICT, ex.getMessage(), request);
	}

	@ExceptionHandler(EmailNotExistsException.class)
	public ResponseEntity<ErrorResponse> userEmailExceptionHandler(EmailNotExistsException ex, HttpServletRequest request) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}

	@ExceptionHandler(PasswordNotMatchException.class)
	public ResponseEntity<ErrorResponse> passwordNotMatchExceptionHandler(PasswordNotMatchException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
	}

	@ExceptionHandler(CartRecordDeletionException.class)
	public ResponseEntity<ErrorResponse> CartRecordDeletionExceptionHandler(CartRecordDeletionException ex, HttpServletRequest request) {
		return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request);
	}

	@ExceptionHandler(CommentRecordDeletionException.class)
	public ResponseEntity<ErrorResponse> CommentRecordDeletionExceptionHandler(CommentRecordDeletionException ex, HttpServletRequest request) {
		return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request);
	}
	
	@ExceptionHandler(UsernameNotFoundException.class)
	public ResponseEntity<ErrorResponse> userNotFoundExceptionHandler(UsernameNotFoundException ex, HttpServletRequest request) {
		log.error(ex.getMessage());
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> ExceptionHandler(Exception ex , HttpServletRequest request) {
		log.error("Something went wrong: " + ex.getMessage());
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong: Try again later", request);
	}
	
	private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest request) {
		ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
				request.getRequestURI());
		return ResponseEntity.status(status).body(body);
	}

}

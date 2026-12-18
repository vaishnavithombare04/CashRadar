
package com.smartatm.exception;

import java.time.LocalDateTime;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalRestExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {

		Map<String, String> errors = new LinkedHashMap<>();

		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}

		return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", errors);
	}

	@ExceptionHandler(AtmNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(AtmNotFoundException ex) {

		return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + ex.getName(), null);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<Map<String, Object>> handleMissingParameter(MissingServletRequestParameterException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Required parameter is missing: " + ex.getParameterName(), null);
	}

	@ExceptionHandler(DuplicateAtmCodeException.class)
	public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateAtmCodeException ex) {

		return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), null);
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {

		return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), null);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidJson(HttpMessageNotReadableException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid JSON request or unsupported field value.", null);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex) {

		return buildResponse(HttpStatus.CONFLICT, "The request conflicts with existing database data.", null);
	}

	private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message, Object errors) {

		Map<String, Object> body = new LinkedHashMap<>();

		body.put("timestamp", LocalDateTime.now());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("message", message);

		if (errors != null) {
			body.put("details", errors);
		}

		return ResponseEntity.status(status).body(body);
	}
}

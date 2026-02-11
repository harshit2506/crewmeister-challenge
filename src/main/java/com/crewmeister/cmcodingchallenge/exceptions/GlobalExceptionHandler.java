package com.crewmeister.cmcodingchallenge.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.crewmeister.cmcodingchallenge.constants.Constants;
import com.crewmeister.cmcodingchallenge.dto.ErrorResponseDTO;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(InvalidPageException.class)
	public ResponseEntity<ErrorResponseDTO> handleInvalidPage(InvalidPageException ex) {
		return badRequest(ex.getMessage());
	}

	@ExceptionHandler(InvalidCursorException.class)
	public ResponseEntity<ErrorResponseDTO> handleInvalidCursorException(InvalidCursorException ex) {
		return badRequest(ex.getMessage());
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponseDTO> handleConstraintViolation(ConstraintViolationException ex) {
		return badRequest(ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return badRequest("Invalid value for query parameter: " + ex.getPropertyName());
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorResponseDTO> handleMissingParam(MissingServletRequestParameterException ex) {
		return badRequest("Missing required query parameter: " + ex.getParameterName());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> String.format("Invalid field '%s': %s", error.getField(), error.getDefaultMessage()))
				.findFirst().orElse("Invalid Request");

		return badRequest(message);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponseDTO> handleNotReadable(HttpMessageNotReadableException ex) {
		return badRequest("Malformed request body");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponseDTO> handleGeneric(Exception ex) {
		return ResponseEntity.internalServerError().body(ErrorResponseDTO.builder().status(500)
				.error("INTERNAL_SERVER_ERROR").message("Unexpected error occurred").build());
	}

	private ResponseEntity<ErrorResponseDTO> badRequest(String message) {
		return ResponseEntity.badRequest()
				.body(ErrorResponseDTO.builder().status(400).error(Constants.BAD_REQUEST).message(message).build());
	}

	@ExceptionHandler(UnsupportedCurrencyException.class)
	public ResponseEntity<ErrorResponseDTO> handleUnsupportedCurrency(UnsupportedCurrencyException ex) {
		return ResponseEntity.unprocessableEntity().body(ErrorResponseDTO.builder().status(422)
				.error(Constants.UNPROCESSABLE_ENTITY).message(ex.getMessage()).build());
	}

	@ExceptionHandler(ExchangeRateNotAvailableException.class)
	public ResponseEntity<ErrorResponseDTO> handleRateNotAvailable(ExchangeRateNotAvailableException ex) {
		return ResponseEntity.unprocessableEntity().body(ErrorResponseDTO.builder().status(422)
				.error(Constants.UNPROCESSABLE_ENTITY).message(ex.getMessage()).build());
	}
}

package com.crewmeister.cmcodingchallenge.exceptions;

public class ExchangeRateNotAvailableException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ExchangeRateNotAvailableException(String message) {
		super(message);
	}
}
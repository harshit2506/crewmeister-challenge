package com.crewmeister.cmcodingchallenge.exceptions;

public class UnsupportedCurrencyException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	private final String currencyCode;

	public UnsupportedCurrencyException(String currencyCode) {
		super("Currency not supported: " + currencyCode);
		this.currencyCode = currencyCode;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}
}

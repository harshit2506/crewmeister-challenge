package com.crewmeister.cmcodingchallenge.exceptions;

public class InvalidPageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public InvalidPageException(int page) {
        super("Page number must be greater than or equal to 1. Provided value: " + page);
    }
}

package com.crewmeister.cmcodingchallenge.constants;

import java.time.LocalDate;
import java.time.ZoneId;

public class Constants {
	
	public static final String BAD_REQUEST = "Bad Request";
	public static final String UNPROCESSABLE_ENTITY = "Unprocessable Entity";
	
	public static final String EXCHANGE_RATE_CACHE = "exchange_rate_cache";
	
	public static final String EUR_BASE_CURRENCY = "EUR";
	
	public static final String SYSTEM_USER = "SYSTEM_USER";
	
	public static final ZoneId BUSINESS_ZONE = ZoneId.of("CET");
	public static final LocalDate MIN_SUPPORTED_DATE = LocalDate.of(1999, 1, 1);

}

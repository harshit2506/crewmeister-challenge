package com.crewmeister.cmcodingchallenge.helper;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

@Component
public class Utils {

	public String createCacheKey(String baseCurrency, String targetCurrency, LocalDate date) {
		return "fx:%s:%s:%s".formatted(baseCurrency, targetCurrency, date);
	}

}

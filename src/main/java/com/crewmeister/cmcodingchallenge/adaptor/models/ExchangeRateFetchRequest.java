package com.crewmeister.cmcodingchallenge.adaptor.models;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ExchangeRateFetchRequest {
	
	private String baseCurrency;
	private String targetCurrency;
	private LocalDate startDate;
	private LocalDate endDate;

}

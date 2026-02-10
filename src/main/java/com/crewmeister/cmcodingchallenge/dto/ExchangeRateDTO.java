package com.crewmeister.cmcodingchallenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
@JsonInclude(value = Include.NON_NULL)
public class ExchangeRateDTO {
	
	private String baseCurrency;
	private String targetCurrency;
	private LocalDate requiredDate;
	private LocalDate rateDate;
	private BigDecimal exchangeRate;
	private BigDecimal convertedAmount;

}

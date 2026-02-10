package com.crewmeister.cmcodingchallenge.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class CurrencyRateDTO {
	private String currency;
	private List<ExchangeRateDTO> rates;
}

package com.crewmeister.cmcodingchallenge.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ExchangeRateBulkResponseDTO {
	private String baseCurrency;
	private List<CurrencyRateDTO> currencyRates;

}

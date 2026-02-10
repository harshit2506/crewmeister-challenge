package com.crewmeister.cmcodingchallenge.exchange.service;

import java.time.LocalDate;

import com.crewmeister.cmcodingchallenge.dto.ExchangeRateBulkResponseDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateQuery;

public interface ExchangeRateService {

	public ExchangeRateDTO getExchangeRate(ExchangeRateQuery forexRate);

	public ExchangeRateBulkResponseDTO getBulkRates(String baseCurrency, String lastTargetCurrency,
			LocalDate lastRateDate, int limit);

}

package com.crewmeister.cmcodingchallenge.adaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchRequest;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchResponse;

public interface ExchangeRateAdaptor {
	
	public Optional<ExchangeRateFetchResponse> getSingleExchangeRate(ExchangeRateFetchRequest request);
	public List<ExchangeRateFetchResponse> getDailyExchangeRate(ExchangeRateFetchRequest request, LocalDate date);
}

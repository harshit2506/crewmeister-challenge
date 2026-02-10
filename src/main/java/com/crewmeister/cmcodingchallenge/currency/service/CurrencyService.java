package com.crewmeister.cmcodingchallenge.currency.service;

import org.springframework.data.domain.PageRequest;

import com.crewmeister.cmcodingchallenge.dto.CurrencyResponseDTO;

public interface CurrencyService {
	
	public CurrencyResponseDTO getAllCurrencies();
	
	public CurrencyResponseDTO getPaginatedCurrencies(PageRequest pageRequest);
	
	public boolean isSupported(String currencyCode);

}

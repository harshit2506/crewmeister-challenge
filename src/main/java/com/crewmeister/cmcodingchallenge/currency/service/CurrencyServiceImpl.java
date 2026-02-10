package com.crewmeister.cmcodingchallenge.currency.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.crewmeister.cmcodingchallenge.currency.mapper.CurrencyMapper;
import com.crewmeister.cmcodingchallenge.dto.CurrencyResponseDTO;
import com.crewmeister.cmcodingchallenge.entities.Currencies;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {
	
	private final CurrencyRepository currencyRepository;
	private final CurrencyMapper currencyTransformer;

	@Override
	public CurrencyResponseDTO getAllCurrencies() {
		List<Currencies> currencies = currencyRepository.findAll();
		return currencyTransformer.tranformCurrencies(currencies);
	}

	@Override
	public CurrencyResponseDTO getPaginatedCurrencies(PageRequest pageRequest) {
		Page<Currencies> currencies = currencyRepository.findAll(pageRequest);
		return currencyTransformer.tranformPaginatedCurrenies(currencies);
	}
	
	@Override
	public boolean isSupported(String currencyCode) {
	    return currencyRepository.existsByCodeIgnoreCase(currencyCode);
	}

}

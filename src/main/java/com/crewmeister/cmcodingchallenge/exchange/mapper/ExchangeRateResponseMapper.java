package com.crewmeister.cmcodingchallenge.exchange.mapper;

import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.adaptor.models.CachedExchangeRate;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateDTO;

@Component
public class ExchangeRateResponseMapper {

	public ExchangeRateDTO fromCache(CachedExchangeRate cached) {
		return new ExchangeRateDTO(cached.baseCurrency(), cached.targetCurrency(), cached.requestedDate(),
				cached.rateDate(), cached.rate(), null);
	}
}

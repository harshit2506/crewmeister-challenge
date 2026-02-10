package com.crewmeister.cmcodingchallenge.exchange.mapper;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.adaptor.models.CachedExchangeRate;
import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;

@Component
public class ExchangeRateEntityMapper {

	public CachedExchangeRate toCached(ExchangeRates entity, LocalDate requestedDate) {
		return new CachedExchangeRate(entity.getBaseCurrency(), entity.getTargetCurrency(), requestedDate,
				entity.getRateDate(), entity.getExchangeRate());
	}
}

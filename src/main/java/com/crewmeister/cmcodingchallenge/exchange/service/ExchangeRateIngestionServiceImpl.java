package com.crewmeister.cmcodingchallenge.exchange.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crewmeister.cmcodingchallenge.adaptor.ExchangeRateAdaptor;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchRequest;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchResponse;
import com.crewmeister.cmcodingchallenge.constants.Constants;
import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;
import com.crewmeister.cmcodingchallenge.helper.Utils;
import com.crewmeister.cmcodingchallenge.repository.ExchangeRateRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateIngestionServiceImpl implements ExchangeRateIngestionService {

	private final ExchangeRateAdaptor exchangeRateAdaptor;
	private final ExchangeRateRepository exchangeRateRepository;
	private final CacheManager cacheManager;
	private final Utils utilities;
	
	@Transactional
	public void ingestDailyRates(LocalDate date) {

		List<ExchangeRateFetchResponse> dailyRates = exchangeRateAdaptor.getDailyExchangeRate(ExchangeRateFetchRequest.builder()
				.baseCurrency(Constants.EUR_BASE_CURRENCY).targetCurrency("").startDate(date).build(), date);
		log.info("Exchange Rates Updated for today : {}", dailyRates);

		var cache = cacheManager.getCache(Constants.EXCHANGE_RATE_CACHE);
		for (ExchangeRateFetchResponse rate : dailyRates) {
			exchangeRateRepository.save(ExchangeRates.builder().baseCurrency(rate.baseCurrency())
					.targetCurrency(rate.targetCurrency()).exchangeRate(rate.rate()).rateDate(rate.date())
					.createdBy(Constants.SYSTEM_USER).updatedBy(Constants.SYSTEM_USER).build());
			String cacheKey = utilities.createCacheKey(rate.baseCurrency(), rate.targetCurrency(), rate.date());
			cache.evictIfPresent(cacheKey);
		}

		log.info("Exchange ingestion completed for {} — {} rates processed", date, dailyRates.size());
	}
}
package com.crewmeister.cmcodingchallenge.exchange.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.cache.CacheManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.crewmeister.cmcodingchallenge.adaptor.models.CachedExchangeRate;
import com.crewmeister.cmcodingchallenge.constants.Constants;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateBulkResponseDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateQuery;
import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;
import com.crewmeister.cmcodingchallenge.exceptions.ExchangeRateNotAvailableException;
import com.crewmeister.cmcodingchallenge.exchange.mapper.ExchangeRateBulkMapper;
import com.crewmeister.cmcodingchallenge.exchange.mapper.ExchangeRateEntityMapper;
import com.crewmeister.cmcodingchallenge.exchange.mapper.ExchangeRateResponseMapper;
import com.crewmeister.cmcodingchallenge.helper.Utils;
import com.crewmeister.cmcodingchallenge.repository.ExchangeRateRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateServiceImpl implements ExchangeRateService {
	private final ExchangeRateRepository exchangeRateRepository;
	private final CacheManager cacheManager;
	private final Utils utilities;
	private final ExchangeRateResponseMapper responseMapper;
	private final ExchangeRateEntityMapper entityMapper;
	private final ExchangeRateBulkMapper bulkMapper;

	@Override
	public ExchangeRateDTO getExchangeRate(ExchangeRateQuery exchangeRateQuery) {
		var cache = cacheManager.getCache(Constants.EXCHANGE_RATE_CACHE);
		var cacheKey = utilities.createCacheKey(exchangeRateQuery.baseCurrency(), exchangeRateQuery.targetCurrency(),
				exchangeRateQuery.date());
		CachedExchangeRate cachedResponse = cache.get(cacheKey, CachedExchangeRate.class);
		if (cachedResponse != null) {
			log.info("Cache Hit for : {}", cacheKey);
			return responseMapper.fromCache(cachedResponse);
		}
		log.info("Cache Miss for : {}", cacheKey);
		var entity = exchangeRateRepository
				.findTopByBaseCurrencyAndTargetCurrencyAndRateDateLessThanEqualOrderByRateDateDesc(
						exchangeRateQuery.baseCurrency(), exchangeRateQuery.targetCurrency(), exchangeRateQuery.date())
				.orElseThrow(() -> new ExchangeRateNotAvailableException(
						String.format("No exchange rate available for currency '%s' on date %s",
								exchangeRateQuery.targetCurrency(), exchangeRateQuery.date())));
		CachedExchangeRate cached = entityMapper.toCached(entity, exchangeRateQuery.date());
		cache.put(cacheKey, cached);
		return responseMapper.fromCache(cached);
	}

	@Override
	public ExchangeRateBulkResponseDTO getBulkRates(String baseCurrency, String lastTargetCurrency,
			LocalDate lastRateDate, int limit) {
		Pageable pageable = PageRequest.of(0, limit);
		List<ExchangeRates> entities;
		if (lastTargetCurrency == null && lastRateDate == null) {
			entities = exchangeRateRepository.findByBaseCurrencyOrderByTargetCurrencyAscRateDateAscIdAsc(baseCurrency,
					pageable);
		} else {
			entities = exchangeRateRepository.findNextPage(baseCurrency, lastTargetCurrency, lastRateDate, pageable);
		}

		return bulkMapper.toBulkResponse(baseCurrency, entities);
	}

}

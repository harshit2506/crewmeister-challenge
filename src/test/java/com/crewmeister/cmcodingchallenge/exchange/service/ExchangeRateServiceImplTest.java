package com.crewmeister.cmcodingchallenge.exchange.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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

public class ExchangeRateServiceImplTest {

	@Mock
	private ExchangeRateRepository exchangeRateRepository;

	@Mock
	private CacheManager cacheManager;

	@Mock
	private Utils utilities;

	@Mock
	private ExchangeRateResponseMapper responseMapper;

	@Mock
	private ExchangeRateEntityMapper entityMapper;

	@Mock
	private ExchangeRateBulkMapper bulkMapper;

	@InjectMocks
	private ExchangeRateServiceImpl exchangeRateService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testGetExchangeRate_CacheHit() {
		// Arrange
		ExchangeRateQuery query = new ExchangeRateQuery("EUR", "USD", LocalDate.of(2023, 10, 1), null);
		String cacheKey = "USD-EUR-2023-10-01";
		CachedExchangeRate cachedRate = new CachedExchangeRate("EUR", "USD", LocalDate.of(2023, 10, 1),
				LocalDate.of(2023, 9, 30), new BigDecimal(1.12));
		ExchangeRateDTO expectedResponse = new ExchangeRateDTO("EUR", "USD", LocalDate.of(2023, 10, 1),
				LocalDate.of(2023, 9, 30), new BigDecimal(1.12), null);

		Cache cache = mock(Cache.class);
		when(cacheManager.getCache(Constants.EXCHANGE_RATE_CACHE)).thenReturn(cache);
		when(utilities.createCacheKey(query.baseCurrency(), query.targetCurrency(), query.date())).thenReturn(cacheKey);
		when(cache.get(cacheKey, CachedExchangeRate.class)).thenReturn(cachedRate);
		when(responseMapper.fromCache(cachedRate)).thenReturn(expectedResponse);

		// Act
		ExchangeRateDTO result = exchangeRateService.getExchangeRate(query);

		// Assert
		assertEquals(expectedResponse, result);
		verify(cacheManager).getCache(Constants.EXCHANGE_RATE_CACHE);
		verify(cache).get(cacheKey, CachedExchangeRate.class);
		verify(responseMapper).fromCache(cachedRate);
	}
	
	@Test
	void testGetExchangeRate_GetAmount_CacheHit() {
		// Arrange
		ExchangeRateQuery query = new ExchangeRateQuery("EUR", "USD", LocalDate.of(2023, 10, 1), new BigDecimal(2));
		String cacheKey = "USD:EUR:2023-10-01";
		CachedExchangeRate cachedRate = new CachedExchangeRate("EUR", "USD", LocalDate.of(2023, 10, 1),
				LocalDate.of(2023, 9, 30), new BigDecimal(1.12));
		ExchangeRateDTO expectedResponse = new ExchangeRateDTO("EUR", "USD", LocalDate.of(2023, 10, 1),
				LocalDate.of(2023, 9, 30), new BigDecimal(1.12), new BigDecimal(2.24));

		Cache cache = mock(Cache.class);
		when(cacheManager.getCache(Constants.EXCHANGE_RATE_CACHE)).thenReturn(cache);
		when(utilities.createCacheKey(query.baseCurrency(), query.targetCurrency(), query.date())).thenReturn(cacheKey);
		when(cache.get(cacheKey, CachedExchangeRate.class)).thenReturn(cachedRate);
		when(responseMapper.fromCache(cachedRate)).thenReturn(expectedResponse);

		// Act
		ExchangeRateDTO result = exchangeRateService.getExchangeRate(query);

		// Assert
		assertEquals(expectedResponse, result);
		verify(cacheManager).getCache(Constants.EXCHANGE_RATE_CACHE);
		verify(cache).get(cacheKey, CachedExchangeRate.class);
		verify(responseMapper).fromCache(cachedRate);
	}

	@Test
	void testGetExchangeRate_CacheMiss() {
		// Arrange
		ExchangeRateQuery query = new ExchangeRateQuery("EUR", "USD", LocalDate.of(2023, 10, 1), null);
		String cacheKey = "USD-EUR-2023-10-01";
		ExchangeRates entity = mock(ExchangeRates.class);
		CachedExchangeRate cachedRate = new CachedExchangeRate("EUR", "USD", LocalDate.of(2023, 10, 1),
				LocalDate.of(2023, 9, 30), new BigDecimal(1.12));
		ExchangeRateDTO expectedResponse = new ExchangeRateDTO("EUR", "USD", LocalDate.of(2023, 10, 1),
				LocalDate.of(2023, 9, 30), new BigDecimal(1.12), null);

		Cache cache = mock(Cache.class);
		when(cacheManager.getCache(Constants.EXCHANGE_RATE_CACHE)).thenReturn(cache);
		when(utilities.createCacheKey(query.baseCurrency(), query.targetCurrency(), query.date())).thenReturn(cacheKey);
		when(cache.get(cacheKey, CachedExchangeRate.class)).thenReturn(null);
		when(exchangeRateRepository.findTopByBaseCurrencyAndTargetCurrencyAndRateDateLessThanEqualOrderByRateDateDesc(
				query.baseCurrency(), query.targetCurrency(), query.date())).thenReturn(Optional.of(entity));
		when(entityMapper.toCached(entity, query.date())).thenReturn(cachedRate);
		when(responseMapper.fromCache(cachedRate)).thenReturn(expectedResponse);

		// Act
		ExchangeRateDTO result = exchangeRateService.getExchangeRate(query);

		// Assert
		assertEquals(expectedResponse, result);
		verify(cacheManager).getCache(Constants.EXCHANGE_RATE_CACHE);
		verify(cache).get(cacheKey, CachedExchangeRate.class);
		verify(exchangeRateRepository)
				.findTopByBaseCurrencyAndTargetCurrencyAndRateDateLessThanEqualOrderByRateDateDesc(query.baseCurrency(),
						query.targetCurrency(), query.date());
		verify(entityMapper).toCached(entity, query.date());
		verify(responseMapper).fromCache(cachedRate);
		verify(cache).put(cacheKey, cachedRate);
	}

	@Test
	void testGetExchangeRate_ThrowsException() {
		// Arrange
		ExchangeRateQuery query = new ExchangeRateQuery("EUR", "USD", LocalDate.of(2023, 10, 1), null);
		String cacheKey = "USD-EUR-2023-10-01";

		Cache cache = mock(Cache.class);
		when(cacheManager.getCache(Constants.EXCHANGE_RATE_CACHE)).thenReturn(cache);
		when(utilities.createCacheKey(query.baseCurrency(), query.targetCurrency(), query.date())).thenReturn(cacheKey);
		when(cache.get(cacheKey, CachedExchangeRate.class)).thenReturn(null);
		when(exchangeRateRepository.findTopByBaseCurrencyAndTargetCurrencyAndRateDateLessThanEqualOrderByRateDateDesc(
				query.baseCurrency(), query.targetCurrency(), query.date())).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ExchangeRateNotAvailableException.class, () -> exchangeRateService.getExchangeRate(query));
		verify(cacheManager).getCache(Constants.EXCHANGE_RATE_CACHE);
		verify(cache).get(cacheKey, CachedExchangeRate.class);
		verify(exchangeRateRepository)
				.findTopByBaseCurrencyAndTargetCurrencyAndRateDateLessThanEqualOrderByRateDateDesc(query.baseCurrency(),
						query.targetCurrency(), query.date());
	}

	@Test
	void testGetBulkRates_FirstPage() {
		// Arrange
		String baseCurrency = "EUR";
		int limit = 10;
		Pageable pageable = PageRequest.of(0, limit);
		List<ExchangeRates> entities = List.of(mock(ExchangeRates.class), mock(ExchangeRates.class));
		ExchangeRateBulkResponseDTO expectedResponse = mock(ExchangeRateBulkResponseDTO.class);

		when(exchangeRateRepository.findByBaseCurrencyOrderByTargetCurrencyAscRateDateAscIdAsc(baseCurrency, pageable))
				.thenReturn(entities);
		when(bulkMapper.toBulkResponse(baseCurrency, entities)).thenReturn(expectedResponse);

		// Act
		ExchangeRateBulkResponseDTO result = exchangeRateService.getBulkRates(baseCurrency, null, null, limit);

		// Assert
		assertEquals(expectedResponse, result);
		verify(exchangeRateRepository).findByBaseCurrencyOrderByTargetCurrencyAscRateDateAscIdAsc(baseCurrency,
				pageable);
		verify(bulkMapper).toBulkResponse(baseCurrency, entities);
	}

	@Test
	void testGetBulkRates_SubsequentPage() {
		// Arrange
		String baseCurrency = "EUR";
		String lastTargetCurrency = "USD";
		LocalDate lastRateDate = LocalDate.of(2023, 10, 1);
		int limit = 10;
		Pageable pageable = PageRequest.of(0, limit);
		List<ExchangeRates> entities = List.of(mock(ExchangeRates.class), mock(ExchangeRates.class));
		ExchangeRateBulkResponseDTO expectedResponse = mock(ExchangeRateBulkResponseDTO.class);

		when(exchangeRateRepository.findNextPage(baseCurrency, lastTargetCurrency, lastRateDate, pageable))
				.thenReturn(entities);
		when(bulkMapper.toBulkResponse(baseCurrency, entities)).thenReturn(expectedResponse);

		// Act
		ExchangeRateBulkResponseDTO result = exchangeRateService.getBulkRates(baseCurrency, lastTargetCurrency,
				lastRateDate, limit);

		// Assert
		assertEquals(expectedResponse, result);
		verify(exchangeRateRepository).findNextPage(baseCurrency, lastTargetCurrency, lastRateDate, pageable);
		verify(bulkMapper).toBulkResponse(baseCurrency, entities);
	}
}
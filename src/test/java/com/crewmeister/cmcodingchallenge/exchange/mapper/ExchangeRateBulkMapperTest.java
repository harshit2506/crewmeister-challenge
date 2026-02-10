package com.crewmeister.cmcodingchallenge.exchange.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateBulkResponseDTO;
import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;

@ExtendWith(MockitoExtension.class)
public class ExchangeRateBulkMapperTest {
	
	@InjectMocks
	private ExchangeRateBulkMapper exchangeRateBulkMapper;

	@Test
	void testToBulkResponse() {
		// Arrange
		String baseCurrency = "EUR";

		ExchangeRates rate1 = mock(ExchangeRates.class);
		ExchangeRates rate2 = mock(ExchangeRates.class);
		ExchangeRates rate3 = mock(ExchangeRates.class);

		// Mock data for rate1
		org.mockito.Mockito.when(rate1.getTargetCurrency()).thenReturn("INR");
		org.mockito.Mockito.when(rate1.getExchangeRate()).thenReturn(new BigDecimal(1.12));
		org.mockito.Mockito.when(rate1.getRateDate()).thenReturn(LocalDate.of(2023, 10, 1));

		// Mock data for rate2
		org.mockito.Mockito.when(rate2.getTargetCurrency()).thenReturn("IDR");
		org.mockito.Mockito.when(rate2.getExchangeRate()).thenReturn(new BigDecimal(0.85));
		org.mockito.Mockito.when(rate2.getRateDate()).thenReturn(LocalDate.of(2023, 10, 1));

		// Mock data for rate3
		org.mockito.Mockito.when(rate3.getTargetCurrency()).thenReturn("INR");
		org.mockito.Mockito.when(rate3.getExchangeRate()).thenReturn(new BigDecimal(1.15));
		org.mockito.Mockito.when(rate3.getRateDate()).thenReturn(LocalDate.of(2023, 10, 2));

		List<ExchangeRates> entities = Arrays.asList(rate1, rate2, rate3);

		// Act
		ExchangeRateBulkResponseDTO result = exchangeRateBulkMapper.toBulkResponse(baseCurrency, entities);

		// Assert
		assertEquals(baseCurrency, result.getBaseCurrency());
		assertEquals(2, result.getCurrencyRates().size());

		CurrencyRateDTO eurRates = result.getCurrencyRates().stream().filter(c -> c.getCurrency().equals("INR"))
				.findFirst().orElseThrow();
		assertEquals(2, eurRates.getRates().size());
		assertEquals(new BigDecimal(1.12), eurRates.getRates().get(0).getExchangeRate());
		assertEquals(LocalDate.of(2023, 10, 1), eurRates.getRates().get(0).getRateDate());
		assertEquals(new BigDecimal(1.15), eurRates.getRates().get(1).getExchangeRate());
		assertEquals(LocalDate.of(2023, 10, 2), eurRates.getRates().get(1).getRateDate());

		CurrencyRateDTO gbpRates = result.getCurrencyRates().stream().filter(c -> c.getCurrency().equals("IDR"))
				.findFirst().orElseThrow();
		assertEquals(1, gbpRates.getRates().size());
		assertEquals(new BigDecimal(0.85), gbpRates.getRates().get(0).getExchangeRate());
		assertEquals(LocalDate.of(2023, 10, 1), gbpRates.getRates().get(0).getRateDate());
	}
}
package com.crewmeister.cmcodingchallenge.exchange.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crewmeister.cmcodingchallenge.adaptor.models.CachedExchangeRate;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateDTO;

@ExtendWith(MockitoExtension.class)
class ExchangeRateResponseMapperTest {

    @Mock
    private CachedExchangeRate cachedExchangeRate;

    private ExchangeRateResponseMapper exchangeRateResponseMapper;

    @BeforeEach
    void setUp() {
        exchangeRateResponseMapper = new ExchangeRateResponseMapper();
    }

    @Test
    void testFromCache() {
        // Arrange
        String baseCurrency = "USD";
        String targetCurrency = "EUR";
        LocalDate requestedDate = LocalDate.of(2023, 10, 1);
        LocalDate rateDate = LocalDate.of(2023, 9, 30);
        BigDecimal rate = new BigDecimal(1.45);

        when(cachedExchangeRate.baseCurrency()).thenReturn(baseCurrency);
        when(cachedExchangeRate.targetCurrency()).thenReturn(targetCurrency);
        when(cachedExchangeRate.requestedDate()).thenReturn(requestedDate);
        when(cachedExchangeRate.rateDate()).thenReturn(rateDate);
        when(cachedExchangeRate.rate()).thenReturn(rate);

        // Act
        ExchangeRateDTO result = exchangeRateResponseMapper.fromCache(cachedExchangeRate);

        // Assert
        assertEquals(baseCurrency, result.getBaseCurrency());
        assertEquals(targetCurrency, result.getTargetCurrency());
        assertEquals(requestedDate, result.getRequiredDate());
        assertEquals(rateDate, result.getRateDate());
        assertEquals(rate, result.getExchangeRate());
    }
}
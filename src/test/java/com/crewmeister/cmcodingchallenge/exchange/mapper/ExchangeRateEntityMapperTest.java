package com.crewmeister.cmcodingchallenge.exchange.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crewmeister.cmcodingchallenge.adaptor.models.CachedExchangeRate;
import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;

@ExtendWith(MockitoExtension.class)
public class ExchangeRateEntityMapperTest {

    @Mock
    private ExchangeRates exchangeRates;

    @InjectMocks
    private ExchangeRateEntityMapper exchangeRateEntityMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testToCached() {
        // Arrange
        String baseCurrency = "USD";
        String targetCurrency = "EUR";
        LocalDate requestedDate = LocalDate.of(2023, 10, 1);
        LocalDate rateDate = LocalDate.of(2023, 9, 30);
        BigDecimal exchangeRate = new BigDecimal(1.678);

        when(exchangeRates.getBaseCurrency()).thenReturn(baseCurrency);
        when(exchangeRates.getTargetCurrency()).thenReturn(targetCurrency);
        when(exchangeRates.getRateDate()).thenReturn(rateDate);
        when(exchangeRates.getExchangeRate()).thenReturn(exchangeRate);

        // Act
        CachedExchangeRate result = exchangeRateEntityMapper.toCached(exchangeRates, requestedDate);

        // Assert
        assertEquals(baseCurrency, result.baseCurrency());
        assertEquals(targetCurrency, result.targetCurrency());
        assertEquals(requestedDate, result.requestedDate());
        assertEquals(rateDate, result.rateDate());
        assertEquals(exchangeRate, result.rate());
    }
}
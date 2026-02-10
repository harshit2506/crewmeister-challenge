package com.crewmeister.cmcodingchallenge.currency.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDTO;
import com.crewmeister.cmcodingchallenge.dto.CurrencyResponseDTO;
import com.crewmeister.cmcodingchallenge.dto.PaginationDTO;
import com.crewmeister.cmcodingchallenge.entities.Currencies;

@ExtendWith(MockitoExtension.class)
class CurrencyMapperTest {
	
	@InjectMocks
    private CurrencyMapper currencyMapper;
    

    @Test
    void testTranformCurrencies() {
        // Arrange
        Currencies currency1 = mock(Currencies.class);
        Currencies currency2 = mock(Currencies.class);

        when(currency1.getCode()).thenReturn("USD");
        when(currency1.getDescription()).thenReturn("United States Dollar");
        when(currency1.getStatus()).thenReturn("Active");

        when(currency2.getCode()).thenReturn("EUR");
        when(currency2.getDescription()).thenReturn("Euro");
        when(currency2.getStatus()).thenReturn("Active");

        List<Currencies> currencies = List.of(currency1, currency2);

        // Act
        CurrencyResponseDTO result = currencyMapper.tranformCurrencies(currencies);

        // Assert
        assertEquals(2, result.getCurrencies().size());
        CurrencyDTO currencyDTO1 = result.getCurrencies().get(0);
        assertEquals("USD", currencyDTO1.getCurrencyCode());
        assertEquals("United States Dollar", currencyDTO1.getCurrencyDescription());
        assertEquals("Active", currencyDTO1.getCurrencyStatus());

        CurrencyDTO currencyDTO2 = result.getCurrencies().get(1);
        assertEquals("EUR", currencyDTO2.getCurrencyCode());
        assertEquals("Euro", currencyDTO2.getCurrencyDescription());
        assertEquals("Active", currencyDTO2.getCurrencyStatus());
    }

    @Test
    void testTranformPaginatedCurrenies() {
        // Arrange
        Currencies currency1 = mock(Currencies.class);
        Currencies currency2 = mock(Currencies.class);

        when(currency1.getCode()).thenReturn("USD");
        when(currency1.getDescription()).thenReturn("United States Dollar");
        when(currency1.getStatus()).thenReturn("Active");

        when(currency2.getCode()).thenReturn("EUR");
        when(currency2.getDescription()).thenReturn("Euro");
        when(currency2.getStatus()).thenReturn("Active");

        List<Currencies> currenciesList = List.of(currency1, currency2);
        PageRequest pageRequest = PageRequest.of(0, 2);
        Page<Currencies> currenciesPage = new PageImpl<>(currenciesList, pageRequest, 5);

        // Act
        CurrencyResponseDTO result = currencyMapper.tranformPaginatedCurrenies(currenciesPage);

        // Assert
        assertEquals(2, result.getCurrencies().size());
        PaginationDTO pagination = result.getPaginationData();
        assertEquals(1, pagination.getPageNumber());
        assertEquals(2, pagination.getPageSize());
        assertEquals(3, pagination.getTotalPages());
        assertEquals(true, pagination.isFirst());
        assertEquals(false, pagination.isLast());

        CurrencyDTO currencyDTO1 = result.getCurrencies().get(0);
        assertEquals("USD", currencyDTO1.getCurrencyCode());
        assertEquals("United States Dollar", currencyDTO1.getCurrencyDescription());
        assertEquals("Active", currencyDTO1.getCurrencyStatus());

        CurrencyDTO currencyDTO2 = result.getCurrencies().get(1);
        assertEquals("EUR", currencyDTO2.getCurrencyCode());
        assertEquals("Euro", currencyDTO2.getCurrencyDescription());
        assertEquals("Active", currencyDTO2.getCurrencyStatus());
    }
}
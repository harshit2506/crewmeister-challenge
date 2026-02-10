package com.crewmeister.cmcodingchallenge.currency.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.crewmeister.cmcodingchallenge.currency.mapper.CurrencyMapper;
import com.crewmeister.cmcodingchallenge.dto.CurrencyResponseDTO;
import com.crewmeister.cmcodingchallenge.entities.Currencies;
import com.crewmeister.cmcodingchallenge.repository.CurrencyRepository;

public class CurrencyServiceImplTest {

	@Mock
	private CurrencyRepository currencyRepository;

	@Mock
	private CurrencyMapper currencyMapper;

	@InjectMocks
	private CurrencyServiceImpl currencyService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void testGetAllCurrencies() {
		// Arrange
		List<Currencies> currencies = List.of(mock(Currencies.class), mock(Currencies.class));
		CurrencyResponseDTO expectedResponse = mock(CurrencyResponseDTO.class);

		when(currencyRepository.findAll()).thenReturn(currencies);
		when(currencyMapper.tranformCurrencies(currencies)).thenReturn(expectedResponse);

		// Act
		CurrencyResponseDTO result = currencyService.getAllCurrencies();

		// Assert
		assertEquals(expectedResponse, result);
		verify(currencyRepository).findAll();
		verify(currencyMapper).tranformCurrencies(currencies);
	}

	@Test
	void testGetPaginatedCurrencies() {
		// Arrange
		PageRequest pageRequest = PageRequest.of(0, 10);
		List<Currencies> currenciesList = List.of(mock(Currencies.class), mock(Currencies.class));
		Page<Currencies> currenciesPage = new PageImpl<>(currenciesList, pageRequest, currenciesList.size());
		CurrencyResponseDTO expectedResponse = mock(CurrencyResponseDTO.class);

		when(currencyRepository.findAll(pageRequest)).thenReturn(currenciesPage);
		when(currencyMapper.tranformPaginatedCurrenies(currenciesPage)).thenReturn(expectedResponse);

		// Act
		CurrencyResponseDTO result = currencyService.getPaginatedCurrencies(pageRequest);

		// Assert
		assertEquals(expectedResponse, result);
		verify(currencyRepository).findAll(pageRequest);
		verify(currencyMapper).tranformPaginatedCurrenies(currenciesPage);
	}

	@Test
	void testIsSupported() {
		// Arrange
		String currencyCode = "USD";
		when(currencyRepository.existsByCodeIgnoreCase(currencyCode)).thenReturn(true);

		// Act
		boolean result = currencyService.isSupported(currencyCode);

		// Assert
		assertTrue(result);
	}
	
	@Test
	void testIsSupportedfalse() {
		// Arrange
		String currencyCode = "ZKR";
		when(currencyRepository.existsByCodeIgnoreCase(currencyCode)).thenReturn(false);

		// Act
		boolean result = currencyService.isSupported(currencyCode);

		// Assert
		assertFalse(result);
	}
}
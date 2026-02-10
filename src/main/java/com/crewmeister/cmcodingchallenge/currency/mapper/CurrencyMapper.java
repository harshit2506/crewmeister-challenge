package com.crewmeister.cmcodingchallenge.currency.mapper;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.dto.CurrencyDTO;
import com.crewmeister.cmcodingchallenge.dto.CurrencyResponseDTO;
import com.crewmeister.cmcodingchallenge.dto.PaginationDTO;
import com.crewmeister.cmcodingchallenge.entities.Currencies;

@Component
public class CurrencyMapper {

	public CurrencyResponseDTO tranformCurrencies(List<Currencies> currencies) {
		return CurrencyResponseDTO.builder().currencies(mapCurrencies(currencies)).build();
	}

	public CurrencyResponseDTO tranformPaginatedCurrenies(Page<Currencies> currencies) {
		PaginationDTO pagination = PaginationDTO.builder().isFirst(currencies.isFirst()).isLast(currencies.isLast())
				.pageNumber(currencies.getNumber()+1).pageSize(currencies.getSize())
				.totalPages(currencies.getTotalPages()).build();

		return CurrencyResponseDTO.builder().currencies(mapCurrencies(currencies.getContent()))
				.paginationData(pagination).build();
	}

	private List<CurrencyDTO> mapCurrencies(List<Currencies> currencies) {
		return currencies.stream()
				.map(currency -> CurrencyDTO.builder().currencyCode(currency.getCode())
						.currencyDescription(currency.getDescription()).currencyStatus(currency.getStatus()).build())
				.toList();
	}

}

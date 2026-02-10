package com.crewmeister.cmcodingchallenge.exchange.mapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.dto.CurrencyRateDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateBulkResponseDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateDTO;
import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ExchangeRateBulkMapper {

	public ExchangeRateBulkResponseDTO toBulkResponse(String baseCurrency, List<ExchangeRates> entities) {

		log.info("Entities received in bulk Mapping :{}", entities.toString());
		Map<String, List<ExchangeRateDTO>> grouped = entities.stream()
				.collect(
						Collectors
								.groupingBy(ExchangeRates::getTargetCurrency, LinkedHashMap::new,
										Collectors
												.mapping(
														e -> ExchangeRateDTO.builder().exchangeRate(e.getExchangeRate())
																.rateDate(e.getRateDate()).build(),
														Collectors.toList())));
		log.info("Map created for Bulk Mapping :{}", grouped);

		List<CurrencyRateDTO> currencies = grouped.entrySet().stream()
				.map(e -> CurrencyRateDTO.builder().currency(e.getKey()).rates(e.getValue()).build()).toList();

		return ExchangeRateBulkResponseDTO.builder().baseCurrency(baseCurrency).currencyRates(currencies).build();
	}

}

package com.crewmeister.cmcodingchallenge.adaptor.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.adaptor.models.BundesbankResponse;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchRequest;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchResponse;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SdmxForexMapper {

	private static final String CURRENCY_DIMENSION_ID = "BBK_STD_CURRENCY";
	private static final String BASE_CURRENCY = "EUR";

	public List<ExchangeRateFetchResponse> toExchangeRates(BundesbankResponse response, LocalDate fallbackDate) {
		log.info("Bundesbank rates to be converted:{}", response);
		if (response == null || response.data() == null || response.data().dataSets() == null
				|| response.data().dataSets().isEmpty() || response.data().structure() == null) {
			return Collections.emptyList();
		}
		List<String> currencies = extractCurrencies(response);
		if (currencies.isEmpty()) {
			return Collections.emptyList();
		}
		log.info("Currency List fetched from Bundesbank : {}", currencies);
		List<ExchangeRateFetchResponse> results = new ArrayList<>();
		response.data().dataSets().forEach(dataSet -> {
			if (dataSet.series() == null) {
				return;
			}
			for (Map.Entry<String, ?> entry : dataSet.series().entrySet()) {
				String seriesKey = entry.getKey();
				var series = dataSet.series().get(seriesKey);
				int currencyIndex = extractCurrencyIndex(seriesKey);
				if (series.observations() == null) {
					log.info("No Exchange Rate found for the key : {} and currency : {}", seriesKey, currencyIndex);
					continue;
				}
				
				if (currencyIndex < 0 || currencyIndex >= currencies.size()) {
					continue;
				}
				String targetCurrency = currencies.get(currencyIndex);
				for (var observation : series.observations().entrySet()) {
					List<?> values = observation.getValue();
					if (values == null || values.size() < 2 || values.get(1) == null) {
						continue;
					}
					BigDecimal rate = new BigDecimal(values.get(0).toString());
					results.add(new ExchangeRateFetchResponse(BASE_CURRENCY, targetCurrency, fallbackDate, rate));
				}
			}
		});
		return results;
	}

	public Optional<ExchangeRateFetchResponse> toSingleForexRate(BundesbankResponse response, ExchangeRateFetchRequest request) {

		return toExchangeRates(response, request.getStartDate()).stream()
				.filter(r -> r.baseCurrency().equals(request.getBaseCurrency()))
				.filter(r -> r.targetCurrency().equals(request.getTargetCurrency())).findFirst();
	}

	private static List<String> extractCurrencies(BundesbankResponse response) {

		return response.data().structure().dimensions().series().stream()
				.filter(d -> CURRENCY_DIMENSION_ID.equals(d.id())).findFirst()
				.map(d -> d.values().stream().map(v -> v.id()).toList()).orElse(Collections.emptyList());
	}

	private static int extractCurrencyIndex(String seriesKey) {
		try {
			return Integer.parseInt(seriesKey.split(":")[1]);
		} catch (Exception ex) {
			return -1;
		}
	}

}

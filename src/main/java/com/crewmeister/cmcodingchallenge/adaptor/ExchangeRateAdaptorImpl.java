package com.crewmeister.cmcodingchallenge.adaptor;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.crewmeister.cmcodingchallenge.adaptor.mapper.SdmxForexMapper;
import com.crewmeister.cmcodingchallenge.adaptor.models.BundesbankResponse;
import com.crewmeister.cmcodingchallenge.adaptor.models.CurrencyPair;
import com.crewmeister.cmcodingchallenge.adaptor.models.DataFrequency;
import com.crewmeister.cmcodingchallenge.adaptor.models.DataKey;
import com.crewmeister.cmcodingchallenge.adaptor.models.DataSuffix;
import com.crewmeister.cmcodingchallenge.adaptor.models.DataType;
import com.crewmeister.cmcodingchallenge.adaptor.models.DataVariant;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchRequest;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.util.retry.Retry;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateAdaptorImpl implements ExchangeRateAdaptor {

	private final WebClient bundesBankWebClient;
	private final SdmxForexMapper forexMapper;

	@Value(value = "${bundesbank.flowRef}")
	private String bundesbankFlowRef;

	@Override
	public Optional<ExchangeRateFetchResponse> getSingleExchangeRate(ExchangeRateFetchRequest request) {
		BundesbankResponse response = fetchFromBundesbank(request);
		return forexMapper.toSingleForexRate(response, request);
	}

	@Override
	public List<ExchangeRateFetchResponse> getDailyExchangeRate(ExchangeRateFetchRequest request, LocalDate date) {
		BundesbankResponse response = fetchFromBundesbank(request);
		return forexMapper.toExchangeRates(response, date);
	}

	private BundesbankResponse fetchFromBundesbank(ExchangeRateFetchRequest request) {

		return bundesBankWebClient.get().uri(uriBuilder -> uriBuilder.path("/{series}/{seriesKey}")
				.queryParam("startPeriod", request.getStartDate())
				.queryParam("endPeriod", request.getEndDate() != null ? request.getEndDate() : request.getStartDate())
				.queryParam("format", "sdmx_json").build(bundesbankFlowRef, bundesbankKey(request))).retrieve()
				.onStatus(status -> status.is4xxClientError(), clientResponse -> {
					log.error("Client error while fetching data from Bundesbank: {}", clientResponse.statusCode());
					return clientResponse.bodyToMono(String.class)
							.map(body -> new RuntimeException("Client error: " + body));
				}).onStatus(status -> status.is5xxServerError(), clientResponse -> {
					log.error("Server error while fetching data from Bundesbank: {}", clientResponse.statusCode());
					return clientResponse.bodyToMono(String.class)
							.map(body -> new RuntimeException("Server error: " + body));
				}).bodyToMono(BundesbankResponse.class)
				.retryWhen(Retry.backoff(5, Duration.ofMinutes(15))
						.filter(throwable -> throwable instanceof RuntimeException
								&& throwable.getMessage().contains("No observations found"))
						.onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> new RuntimeException(
								"Exhausted retries due to missing observations", retrySignal.failure())))
				.block();
	}

	private String bundesbankKey(ExchangeRateFetchRequest request) {
		DataKey series = new DataKey(DataFrequency.D,
				new CurrencyPair(request.getBaseCurrency(), request.getTargetCurrency()), DataType.BB, DataSuffix.AC,
				DataVariant.V000);
		return series.pathKey();
	}

}

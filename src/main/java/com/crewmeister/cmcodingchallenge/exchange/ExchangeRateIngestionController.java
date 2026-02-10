package com.crewmeister.cmcodingchallenge.exchange;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crewmeister.cmcodingchallenge.exchange.service.ExchangeRateIngestionService;
import com.crewmeister.cmcodingchallenge.validations.ValidSupportedDate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@RequestMapping
@Slf4j
public class ExchangeRateIngestionController {

	private final ExchangeRateIngestionService ingestionService;

	@PostMapping("v1/exchange-rates/ingest")
	public ResponseEntity<Void> ingestManually(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @ValidSupportedDate LocalDate date) {

		log.info("Manual ingestion triggered for date {}", date);
		ingestionService.ingestDailyRates(date);
		return ResponseEntity.accepted().build();
	}

}

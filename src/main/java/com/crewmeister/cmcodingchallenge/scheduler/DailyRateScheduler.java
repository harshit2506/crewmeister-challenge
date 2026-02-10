package com.crewmeister.cmcodingchallenge.scheduler;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.crewmeister.cmcodingchallenge.exchange.service.ExchangeRateIngestionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyRateScheduler {

	private final ExchangeRateIngestionService exchangeRateIngestionService;

	@Scheduled(cron = "${exchange-rate.ingestion.cron}", zone = "${exchange-rate.timezone}")
	public void ingestDailyExchangeRates() {
		LocalDate todaysDate = LocalDate.now();
		log.info("Initiated Daily Ingestion Process for date :{}", todaysDate);
		exchangeRateIngestionService.ingestDailyRates(todaysDate);
	}

}

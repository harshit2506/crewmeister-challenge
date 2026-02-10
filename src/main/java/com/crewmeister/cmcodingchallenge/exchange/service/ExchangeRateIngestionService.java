package com.crewmeister.cmcodingchallenge.exchange.service;

import java.time.LocalDate;

public interface ExchangeRateIngestionService {
	
	public void ingestDailyRates(LocalDate date);

}

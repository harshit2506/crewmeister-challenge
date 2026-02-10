package com.crewmeister.cmcodingchallenge.adaptor.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRateFetchResponse(String baseCurrency, String targetCurrency, LocalDate date, BigDecimal rate) {

}

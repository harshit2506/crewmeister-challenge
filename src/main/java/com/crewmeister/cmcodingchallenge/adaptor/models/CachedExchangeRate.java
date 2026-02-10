package com.crewmeister.cmcodingchallenge.adaptor.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CachedExchangeRate(
        String baseCurrency,
        String targetCurrency,
        LocalDate requestedDate,
        LocalDate rateDate,
        BigDecimal rate
) {}


package com.crewmeister.cmcodingchallenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.crewmeister.cmcodingchallenge.validations.ValidSupportedDate;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record ExchangeRateQuery(
		@NotBlank @Pattern(regexp = "(?i)^EUR$", message = "Base currency must be EUR") String baseCurrency,
		@NotBlank @Pattern(regexp = "(?i)^(?!EUR$)[A-Z]{3}$", message = "Target currency must be a valid ISO 4217 code and not EUR") String targetCurrency,
		@NotNull @ValidSupportedDate @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
		@Nullable @Positive BigDecimal amount) {

	public ExchangeRateQuery {
		if (baseCurrency == null || baseCurrency.isBlank()) {
			baseCurrency = "EUR";
		}
	}
}

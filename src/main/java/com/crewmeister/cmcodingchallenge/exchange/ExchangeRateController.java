package com.crewmeister.cmcodingchallenge.exchange;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crewmeister.cmcodingchallenge.constants.Constants;
import com.crewmeister.cmcodingchallenge.currency.service.CurrencyService;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateBulkResponseDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateDTO;
import com.crewmeister.cmcodingchallenge.dto.ExchangeRateQuery;
import com.crewmeister.cmcodingchallenge.exceptions.InvalidCursorException;
import com.crewmeister.cmcodingchallenge.exceptions.UnsupportedCurrencyException;
import com.crewmeister.cmcodingchallenge.exchange.service.ExchangeRateService;
import com.crewmeister.cmcodingchallenge.validations.ValidSupportedDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping
@Validated
public class ExchangeRateController {

	private final ExchangeRateService exchangeRateService;
	private final CurrencyService currencyService;

	@GetMapping("v1/exchange-rate")
	public ResponseEntity<ExchangeRateDTO> getExchangeRate(@Valid ExchangeRateQuery requestParameters) {
		if (!currencyService.isSupported(requestParameters.targetCurrency())) {
			throw new UnsupportedCurrencyException(requestParameters.targetCurrency());
		}
		var returnDto = exchangeRateService.getExchangeRate(requestParameters);
		if (requestParameters.amount() != null) {
			this.enrichWithAmount(returnDto, requestParameters.amount());
		}
		return new ResponseEntity<>(returnDto, HttpStatus.OK);

	}

	@GetMapping("v1/exchange-rate/bulk")
	public ResponseEntity<ExchangeRateBulkResponseDTO> getBulkRates(
			@RequestParam(defaultValue = Constants.EUR_BASE_CURRENCY, required= false) @Pattern(regexp = "(?i)^EUR$", message = "Base currency must be EUR") String baseCurrency,
			@RequestParam(required = false) @Pattern(regexp = "(?i)^(?!EUR$)[A-Z]{3}$", message = "Target currency must be a 3-letter ISO code and not EUR") String lastTargetCurrency,
			@RequestParam(required = false) @ValidSupportedDate LocalDate lastRateDate,
			@RequestParam(defaultValue = "50") @Min(value = 0) @Max(200) int limit) {
		if ((lastTargetCurrency == null) != (lastRateDate == null)) {
			throw new InvalidCursorException("Both lastTargetCurrency and lastRateDate must be provided together");
		}
		return new ResponseEntity<>(
				exchangeRateService.getBulkRates(baseCurrency, lastTargetCurrency, lastRateDate, limit), HttpStatus.OK);
	}

	private void enrichWithAmount(ExchangeRateDTO dto, BigDecimal amount) {
		BigDecimal converted = amount.multiply(dto.getExchangeRate()).setScale(6, RoundingMode.HALF_UP);
		dto.setConvertedAmount(converted);
	}

}

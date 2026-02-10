package com.crewmeister.cmcodingchallenge.currency;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crewmeister.cmcodingchallenge.currency.service.CurrencyService;
import com.crewmeister.cmcodingchallenge.dto.CurrencyResponseDTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Validated
public class CurrencyController {

	private final CurrencyService currencyService;

	@GetMapping("/v1/currencies")
	public ResponseEntity<CurrencyResponseDTO> getCurrencies(@RequestParam(defaultValue = "1") @Min(1) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(40) int size) {
		PageRequest pageRequest = PageRequest.of(page - 1, size);
		return new ResponseEntity<>(currencyService.getPaginatedCurrencies(pageRequest), HttpStatus.OK);
	}
}

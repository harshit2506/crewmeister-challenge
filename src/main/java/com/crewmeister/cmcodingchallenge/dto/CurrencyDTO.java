package com.crewmeister.cmcodingchallenge.dto;

import java.io.Serializable;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class CurrencyDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private String currencyCode;
	private String currencyDescription;
	private String currencyStatus;
	
}

package com.crewmeister.cmcodingchallenge.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
@JsonInclude(value = Include.NON_NULL)
public class CurrencyResponseDTO {
	private List<CurrencyDTO> currencies;
	private PaginationDTO paginationData;

}

package com.crewmeister.cmcodingchallenge.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PaginationDTO {
	
	private boolean isFirst;
	private boolean isLast;
	private int totalPages;
	private int pageNumber;
	private int pageSize;

}

package com.crewmeister.cmcodingchallenge.adaptor.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Dimension(String id, String name, Integer keyPosition, @JsonProperty("default") String defaultValue,
		List<DimensionValue> values) {

}

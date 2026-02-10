package com.crewmeister.cmcodingchallenge.adaptor.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Series(Map<String, List<Object>> observations) {
}

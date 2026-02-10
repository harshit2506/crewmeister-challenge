package com.crewmeister.cmcodingchallenge.adaptor.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DataSet(Map<String, Series> series) {
}

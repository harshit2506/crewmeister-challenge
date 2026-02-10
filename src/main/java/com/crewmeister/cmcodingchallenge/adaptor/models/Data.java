package com.crewmeister.cmcodingchallenge.adaptor.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Data(List<DataSet> dataSets, Structure structure) {
}

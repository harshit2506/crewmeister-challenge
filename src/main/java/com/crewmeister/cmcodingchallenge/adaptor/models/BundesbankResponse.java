package com.crewmeister.cmcodingchallenge.adaptor.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BundesbankResponse(Data data) {

}

package com.crewmeister.cmcodingchallenge.adaptor.models;

public record DataKey(DataFrequency frequency, CurrencyPair currencies, DataType type, DataSuffix suffix,
		DataVariant variant) {
	public String pathKey() {
		return String.join(".", frequency.name(), currencies.quote(), currencies.base(), type.name(), suffix.name(),
				variant.name().substring(1));
	}
}

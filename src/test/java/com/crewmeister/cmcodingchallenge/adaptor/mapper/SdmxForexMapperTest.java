package com.crewmeister.cmcodingchallenge.adaptor.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crewmeister.cmcodingchallenge.adaptor.models.BundesbankResponse;
import com.crewmeister.cmcodingchallenge.adaptor.models.Data;
import com.crewmeister.cmcodingchallenge.adaptor.models.DataSet;
import com.crewmeister.cmcodingchallenge.adaptor.models.Dimension;
import com.crewmeister.cmcodingchallenge.adaptor.models.DimensionValue;
import com.crewmeister.cmcodingchallenge.adaptor.models.Dimensions;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchRequest;
import com.crewmeister.cmcodingchallenge.adaptor.models.ExchangeRateFetchResponse;
import com.crewmeister.cmcodingchallenge.adaptor.models.Series;
import com.crewmeister.cmcodingchallenge.adaptor.models.Structure;

@ExtendWith(MockitoExtension.class)
class SdmxForexMapperTest {
	
	@InjectMocks
    private SdmxForexMapper sdmxForexMapper;

    @Test
    void testToExchangeRates_ValidResponse() {
        // Arrange
        BundesbankResponse response = mock(BundesbankResponse.class);
        var data = mock(Data.class);
        var dataSet = mock(DataSet.class);
        var structure = mock(Structure.class);
        var dimension = mock(Dimension.class);
        var series = mock(Series.class);

        when(response.data()).thenReturn(data);
        when(data.dataSets()).thenReturn(List.of(dataSet));
        when(dataSet.series()).thenReturn(Map.of("1:0", series));
        when(series.observations()).thenReturn(Map.of("1", List.of("1.12", "2023-10-01")));
        when(data.structure()).thenReturn(structure);
        when(structure.dimensions()).thenReturn(new Dimensions(List.of(dimension), List.of(dimension), List.of(dimension)));
        when(dimension.id()).thenReturn("BBK_STD_CURRENCY");
        when(dimension.values()).thenReturn(List.of(new DimensionValue("USD", "USD")));

        // Act
        List<ExchangeRateFetchResponse> result = sdmxForexMapper.toExchangeRates(response, LocalDate.of(2023, 10, 1));

        // Assert
        assertEquals(1, result.size());
        ExchangeRateFetchResponse responseItem = result.get(0);
        assertEquals("EUR", responseItem.baseCurrency());
        assertEquals("USD", responseItem.targetCurrency());
        assertEquals(LocalDate.of(2023, 10, 1), responseItem.date());
        assertEquals(new BigDecimal("1.12"), responseItem.rate());
    }

    @Test
    void testToExchangeRates_EmptyResponse() {
        // Arrange
        BundesbankResponse response = mock(BundesbankResponse.class);
        when(response.data()).thenReturn(null);

        // Act
        List<ExchangeRateFetchResponse> result = sdmxForexMapper.toExchangeRates(response, LocalDate.of(2023, 10, 1));

        // Assert
        assertTrue(result.isEmpty());
    }


    @Test
    void testToSingleForexRate_EmptyResponse() {
        // Arrange
        BundesbankResponse response = mock(BundesbankResponse.class);
        ExchangeRateFetchRequest request = new ExchangeRateFetchRequest("EUR", "USD", LocalDate.of(2023, 10, 1), null);

        when(response.data()).thenReturn(null);

        // Act
        Optional<ExchangeRateFetchResponse> result = sdmxForexMapper.toSingleForexRate(response, request);

        // Assert
        assertTrue(result.isEmpty());
    }
}
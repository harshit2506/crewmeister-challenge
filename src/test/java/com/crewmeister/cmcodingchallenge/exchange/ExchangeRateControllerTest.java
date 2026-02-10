package com.crewmeister.cmcodingchallenge.exchange;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ExchangeRateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Test for /v1/exchange-rate with valid parameters
    @Test
    void testGetExchangeRate200() throws Exception {
        mockMvc.perform(get("/v1/exchange-rate")
                        .param("baseCurrency", "EUR")
                        .param("targetCurrency", "INR")
                        .param("date", "2026-02-04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("EUR"))
                .andExpect(jsonPath("$.targetCurrency").value("INR"))
                .andExpect(jsonPath("$.exchangeRate").exists());
    }

    // Test for /v1/exchange-rate with unsupported currency
    @Test
    void testGetExchangeRateUnsupportedCurrency422() throws Exception {
        mockMvc.perform(get("/v1/exchange-rate")
                        .param("baseCurrency", "EUR")
                        .param("targetCurrency", "XYZ")
                        .param("date", "2023-01-01"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Currency not supported: XYZ"));
    }

    // Test for /v1/exchange-rate/bulk with valid parameters
    @Test
    void testGetBulkRates200() throws Exception {
        mockMvc.perform(get("/v1/exchange-rate/bulk")
                        .param("baseCurrency", "EUR")
                        .param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currencyRates").isArray());
    }

    // Test for /v1/exchange-rate/bulk with invalid base currency
    @Test
    void testGetBulkRatesInvalidBaseCurrency400() throws Exception {
        mockMvc.perform(get("/v1/exchange-rate/bulk")
                        .param("baseCurrency", "USD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("getBulkRates.baseCurrency: Base currency must be EUR"));
    }

    // Test for /v1/exchange-rate/bulk with invalid cursor parameters
    @Test
    void testGetBulkRatesInvalidCursor400() throws Exception {
        mockMvc.perform(get("/v1/exchange-rate/bulk")
                        .param("baseCurrency", "EUR")
                        .param("lastTargetCurrency", "USD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Both lastTargetCurrency and lastRateDate must be provided together"));
    }

    // Test for /v1/exchange-rate/bulk with invalid limit
    @Test
    void testGetBulkRatesInvalidLimit400() throws Exception {
        mockMvc.perform(get("/v1/exchange-rate/bulk")
                        .param("baseCurrency", "EUR")
                        .param("limit", "300"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("getBulkRates.limit: must be less than or equal to 200"));
    }
}
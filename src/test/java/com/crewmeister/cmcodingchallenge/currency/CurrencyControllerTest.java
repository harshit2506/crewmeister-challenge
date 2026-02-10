package com.crewmeister.cmcodingchallenge.currency;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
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
class CurrencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetCurrencies200() throws Exception {
        mockMvc.perform(get("/v1/currencies"))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void testGetCurrenciesWithPagination200() throws Exception {
        mockMvc.perform(get("/v1/currencies?page=1&size=10"))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void testGetCurrenciesPageZero400() throws Exception {
        mockMvc.perform(get("/v1/currencies?page=0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetCurrenciesHighPageSize400() throws Exception {
        // Test with missing "size" parameter
        mockMvc.perform(get("/v1/currencies?size=50"))
                .andExpect(status().isBadRequest());
    }
}
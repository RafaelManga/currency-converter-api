package com.currency.converter;

import com.currency.converter.dto.ConversionRequest;
import com.currency.converter.model.ExchangeRateApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CurrencyConverterApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RestTemplate restTemplate;

    private ExchangeRateApiResponse mockApiResponse;

    @BeforeEach
    void setUp() {
        mockApiResponse = new ExchangeRateApiResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setBase("USD");
        mockApiResponse.setDate("2025-10-28");
        mockApiResponse.setTimestamp(System.currentTimeMillis());

        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 0.85);
        rates.put("GBP", 0.73);
        rates.put("JPY", 110.0);
        rates.put("CAD", 1.25);
        mockApiResponse.setRates(rates);

        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(mockApiResponse);
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testConvertCurrencyIntegration() throws Exception {
        ConversionRequest request = new ConversionRequest("USD", "EUR", 100.0);

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("USD"))
                .andExpect(jsonPath("$.to").value("EUR"))
                .andExpect(jsonPath("$.amount").value(100.0))
                .andExpect(jsonPath("$.convertedAmount").value(85.0))
                .andExpect(jsonPath("$.exchangeRate").value(0.85));
    }

    @Test
    void testGetExchangeRatesIntegration() throws Exception {
        mockMvc.perform(get("/api/currency/rates")
                        .param("base", "USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("USD"))
                .andExpect(jsonPath("$.date").value("2025-10-28"))
                .andExpect(jsonPath("$.rates.EUR").value(0.85))
                .andExpect(jsonPath("$.rates.GBP").value(0.73))
                .andExpect(jsonPath("$.rates.JPY").value(110.0));
    }

    @Test
    void testGetSupportedCurrenciesIntegration() throws Exception {
        mockMvc.perform(get("/api/currency/currencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currencies").isArray())
                .andExpect(jsonPath("$.currencies.length()").value(4));
    }

    @Test
    void testConvertCurrencyWithGetMethodIntegration() throws Exception {
        mockMvc.perform(get("/api/currency/convert")
                        .param("from", "USD")
                        .param("to", "JPY")
                        .param("amount", "50.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("USD"))
                .andExpect(jsonPath("$.to").value("JPY"))
                .andExpect(jsonPath("$.amount").value(50.0))
                .andExpect(jsonPath("$.convertedAmount").value(5500.0))
                .andExpect(jsonPath("$.exchangeRate").value(110.0));
    }

    @Test
    void testInvalidCurrencyIntegration() throws Exception {
        ConversionRequest request = new ConversionRequest("USD", "XXX", 100.0);

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Currency Not Found"));
    }

    @Test
    void testValidationErrorIntegration() throws Exception {
        ConversionRequest request = new ConversionRequest("", "EUR", -100.0);

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    void testCaseInsensitiveCurrencyCodeIntegration() throws Exception {
        ConversionRequest request = new ConversionRequest("usd", "eur", 200.0);

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("USD"))
                .andExpect(jsonPath("$.to").value("EUR"))
                .andExpect(jsonPath("$.convertedAmount").value(170.0));
    }
}


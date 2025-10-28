package com.currency.converter.controller;

import com.currency.converter.dto.ConversionRequest;
import com.currency.converter.dto.ConversionResponse;
import com.currency.converter.dto.CurrenciesResponse;
import com.currency.converter.dto.ExchangeRatesResponse;
import com.currency.converter.exception.CurrencyNotFoundException;
import com.currency.converter.service.ExchangeRateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CurrencyConverterController.class)
class CurrencyConverterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExchangeRateService exchangeRateService;

    @Test
    void testConvertCurrency_Post_Success() throws Exception {
        ConversionRequest request = new ConversionRequest("USD", "EUR", 100.0);
        ConversionResponse response = ConversionResponse.builder()
                .from("USD")
                .to("EUR")
                .amount(100.0)
                .convertedAmount(85.0)
                .exchangeRate(0.85)
                .timestamp(LocalDateTime.now().toString())
                .build();

        when(exchangeRateService.convertCurrency(anyString(), anyString(), anyDouble()))
                .thenReturn(response);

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
    void testConvertCurrency_Get_Success() throws Exception {
        ConversionResponse response = ConversionResponse.builder()
                .from("USD")
                .to("GBP")
                .amount(50.0)
                .convertedAmount(36.5)
                .exchangeRate(0.73)
                .timestamp(LocalDateTime.now().toString())
                .build();

        when(exchangeRateService.convertCurrency(anyString(), anyString(), anyDouble()))
                .thenReturn(response);

        mockMvc.perform(get("/api/currency/convert")
                        .param("from", "USD")
                        .param("to", "GBP")
                        .param("amount", "50.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("USD"))
                .andExpect(jsonPath("$.to").value("GBP"))
                .andExpect(jsonPath("$.convertedAmount").value(36.5));
    }

    @Test
    void testConvertCurrency_ValidationError() throws Exception {
        ConversionRequest request = new ConversionRequest("", "EUR", -100.0);

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testConvertCurrency_CurrencyNotFound() throws Exception {
        ConversionRequest request = new ConversionRequest("USD", "XXX", 100.0);

        when(exchangeRateService.convertCurrency(anyString(), anyString(), anyDouble()))
                .thenThrow(new CurrencyNotFoundException("Currency XXX not found"));

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Currency Not Found"));
    }

    @Test
    void testGetExchangeRates_Success() throws Exception {
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 0.85);
        rates.put("GBP", 0.73);

        ExchangeRatesResponse response = ExchangeRatesResponse.builder()
                .base("USD")
                .date("2025-10-28")
                .rates(rates)
                .build();

        when(exchangeRateService.getAllRates(anyString()))
                .thenReturn(response);

        mockMvc.perform(get("/api/currency/rates")
                        .param("base", "USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("USD"))
                .andExpect(jsonPath("$.rates.EUR").value(0.85))
                .andExpect(jsonPath("$.rates.GBP").value(0.73));
    }

    @Test
    void testGetExchangeRates_DefaultBase() throws Exception {
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 0.85);

        ExchangeRatesResponse response = ExchangeRatesResponse.builder()
                .base("USD")
                .date("2025-10-28")
                .rates(rates)
                .build();

        when(exchangeRateService.getAllRates(anyString()))
                .thenReturn(response);

        mockMvc.perform(get("/api/currency/rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("USD"));
    }

    @Test
    void testGetSupportedCurrencies_Success() throws Exception {
        CurrenciesResponse response = CurrenciesResponse.builder()
                .currencies(Arrays.asList("USD", "EUR", "GBP", "JPY"))
                .build();

        when(exchangeRateService.getSupportedCurrencies())
                .thenReturn(response);

        mockMvc.perform(get("/api/currency/currencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currencies").isArray())
                .andExpect(jsonPath("$.currencies.length()").value(4));
    }
}


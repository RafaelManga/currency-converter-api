package com.currency.converter.service;

import com.currency.converter.dto.ConversionResponse;
import com.currency.converter.dto.CurrenciesResponse;
import com.currency.converter.dto.ExchangeRatesResponse;
import com.currency.converter.exception.CurrencyNotFoundException;
import com.currency.converter.exception.ExchangeRateException;
import com.currency.converter.model.ExchangeRateApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExchangeRateService exchangeRateService;

    private ExchangeRateApiResponse mockApiResponse;

    @BeforeEach
    void setUp() {
        exchangeRateService = new ExchangeRateService(restTemplate, "https://api.exchangerate.host");
        
        mockApiResponse = new ExchangeRateApiResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setBase("USD");
        mockApiResponse.setDate("2025-10-28");
        mockApiResponse.setTimestamp(System.currentTimeMillis());
        
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 0.85);
        rates.put("GBP", 0.73);
        rates.put("JPY", 110.0);
        mockApiResponse.setRates(rates);
    }

    @Test
    void testConvertCurrency_Success() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(mockApiResponse);

        ConversionResponse response = exchangeRateService.convertCurrency("USD", "EUR", 100.0);

        assertNotNull(response);
        assertEquals("USD", response.getFrom());
        assertEquals("EUR", response.getTo());
        assertEquals(100.0, response.getAmount());
        assertEquals(85.0, response.getConvertedAmount());
        assertEquals(0.85, response.getExchangeRate());
    }

    @Test
    void testConvertCurrency_InvalidTargetCurrency() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(mockApiResponse);

        assertThrows(CurrencyNotFoundException.class, () ->
                exchangeRateService.convertCurrency("USD", "XXX", 100.0)
        );
    }

    @Test
    void testConvertCurrency_ApiFailure() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenThrow(new RuntimeException("API Error"));

        assertThrows(ExchangeRateException.class, () ->
                exchangeRateService.convertCurrency("USD", "EUR", 100.0)
        );
    }

    @Test
    void testGetAllRates_Success() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(mockApiResponse);

        ExchangeRatesResponse response = exchangeRateService.getAllRates("USD");

        assertNotNull(response);
        assertEquals("USD", response.getBase());
        assertEquals("2025-10-28", response.getDate());
        assertEquals(3, response.getRates().size());
        assertTrue(response.getRates().containsKey("EUR"));
    }

    @Test
    void testGetAllRates_DefaultBaseCurrency() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(mockApiResponse);

        ExchangeRatesResponse response = exchangeRateService.getAllRates(null);

        assertNotNull(response);
        assertEquals("USD", response.getBase());
    }

    @Test
    void testGetSupportedCurrencies_Success() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(mockApiResponse);

        CurrenciesResponse response = exchangeRateService.getSupportedCurrencies();

        assertNotNull(response);
        assertNotNull(response.getCurrencies());
        assertEquals(3, response.getCurrencies().size());
        assertTrue(response.getCurrencies().contains("EUR"));
        assertTrue(response.getCurrencies().contains("GBP"));
        assertTrue(response.getCurrencies().contains("JPY"));
    }

    @Test
    void testGetExchangeRates_UnsuccessfulResponse() {
        ExchangeRateApiResponse unsuccessfulResponse = new ExchangeRateApiResponse();
        unsuccessfulResponse.setSuccess(false);
        
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(unsuccessfulResponse);

        assertThrows(ExchangeRateException.class, () ->
                exchangeRateService.getExchangeRates("USD")
        );
    }

    @Test
    void testGetExchangeRates_NullResponse() {
        when(restTemplate.getForObject(anyString(), eq(ExchangeRateApiResponse.class)))
                .thenReturn(null);

        assertThrows(ExchangeRateException.class, () ->
                exchangeRateService.getExchangeRates("USD")
        );
    }
}


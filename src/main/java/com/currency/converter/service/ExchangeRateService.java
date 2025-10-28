package com.currency.converter.service;

import com.currency.converter.dto.ConversionResponse;
import com.currency.converter.dto.CurrenciesResponse;
import com.currency.converter.dto.ExchangeRatesResponse;
import com.currency.converter.exception.CurrencyNotFoundException;
import com.currency.converter.exception.ExchangeRateException;
import com.currency.converter.model.ExchangeRateApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;

@Service
public class ExchangeRateService {

    private final RestTemplate restTemplate;
    private final String apiUrl;

    public ExchangeRateService(
            RestTemplate restTemplate,
            @Value("${exchange.api.url}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
    }

    @Cacheable(value = "exchangeRates", key = "#baseCurrency")
    public ExchangeRateApiResponse getExchangeRates(String baseCurrency) {
        try {
            String url = apiUrl + "/latest?base=" + baseCurrency.toUpperCase();
            ExchangeRateApiResponse response = restTemplate.getForObject(url, ExchangeRateApiResponse.class);
            
            if (response == null || !response.isSuccess()) {
                throw new ExchangeRateException("Failed to fetch exchange rates");
            }
            
            return response;
        } catch (Exception e) {
            throw new ExchangeRateException("Error fetching exchange rates: " + e.getMessage(), e);
        }
    }

    public ConversionResponse convertCurrency(String from, String to, Double amount) {
        from = from.toUpperCase();
        to = to.toUpperCase();

        ExchangeRateApiResponse ratesResponse = getExchangeRates(from);
        
        if (ratesResponse.getRates() == null || !ratesResponse.getRates().containsKey(to)) {
            throw new CurrencyNotFoundException("Currency " + to + " not found");
        }

        Double exchangeRate = ratesResponse.getRates().get(to);
        Double convertedAmount = amount * exchangeRate;

        return ConversionResponse.builder()
                .from(from)
                .to(to)
                .amount(amount)
                .convertedAmount(convertedAmount)
                .exchangeRate(exchangeRate)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    public ExchangeRatesResponse getAllRates(String baseCurrency) {
        baseCurrency = baseCurrency != null ? baseCurrency.toUpperCase() : "USD";
        
        ExchangeRateApiResponse response = getExchangeRates(baseCurrency);

        return ExchangeRatesResponse.builder()
                .base(response.getBase())
                .date(response.getDate())
                .rates(response.getRates())
                .build();
    }

    public CurrenciesResponse getSupportedCurrencies() {
        ExchangeRateApiResponse response = getExchangeRates("USD");
        
        if (response.getRates() == null) {
            throw new ExchangeRateException("Unable to fetch currencies");
        }

        return CurrenciesResponse.builder()
                .currencies(new ArrayList<>(response.getRates().keySet()))
                .build();
    }
}


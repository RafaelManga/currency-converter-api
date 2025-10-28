package com.currency.converter.controller;

import com.currency.converter.dto.ConversionRequest;
import com.currency.converter.dto.ConversionResponse;
import com.currency.converter.dto.CurrenciesResponse;
import com.currency.converter.dto.ExchangeRatesResponse;
import com.currency.converter.service.ExchangeRateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/currency")
public class CurrencyConverterController {

    private final ExchangeRateService exchangeRateService;

    public CurrencyConverterController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    @PostMapping("/convert")
    public ResponseEntity<ConversionResponse> convertCurrency(@Valid @RequestBody ConversionRequest request) {
        ConversionResponse response = exchangeRateService.convertCurrency(
                request.getFrom(),
                request.getTo(),
                request.getAmount()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/convert")
    public ResponseEntity<ConversionResponse> convertCurrencyGet(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam Double amount) {
        ConversionResponse response = exchangeRateService.convertCurrency(from, to, amount);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rates")
    public ResponseEntity<ExchangeRatesResponse> getExchangeRates(
            @RequestParam(required = false, defaultValue = "USD") String base) {
        ExchangeRatesResponse response = exchangeRateService.getAllRates(base);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/currencies")
    public ResponseEntity<CurrenciesResponse> getSupportedCurrencies() {
        CurrenciesResponse response = exchangeRateService.getSupportedCurrencies();
        return ResponseEntity.ok(response);
    }
}


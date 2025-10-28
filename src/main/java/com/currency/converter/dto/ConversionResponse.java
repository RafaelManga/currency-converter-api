package com.currency.converter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResponse {

    private String from;
    private String to;
    private Double amount;
    private Double convertedAmount;
    private Double exchangeRate;
    private String timestamp;
}


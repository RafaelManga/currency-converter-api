package com.currency.converter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionRequest {

    @NotBlank(message = "Source currency is required")
    private String from;

    @NotBlank(message = "Target currency is required")
    private String to;

    @Positive(message = "Amount must be positive")
    private Double amount;
}


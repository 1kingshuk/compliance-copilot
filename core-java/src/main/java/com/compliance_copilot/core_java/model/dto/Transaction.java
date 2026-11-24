package com.compliance_copilot.core_java.model.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.compliance_copilot.core_java.enums.Currency;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Transaction(
    @NotNull
    UUID transactionId,

    @NotNull 
    UUID accountId,

    @NotNull
    @DecimalMin(value="0.0", inclusive=false)
    @Digits(integer = 18, fraction = 6)
    @JsonFormat(shape=JsonFormat.Shape.STRING)
    BigDecimal amount,

    @NotNull 
    Currency currency,

    @NotBlank 
    String merchantCategory,

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$")
    String countryCode,

    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    Instant timeStampUtc
) {
    
}

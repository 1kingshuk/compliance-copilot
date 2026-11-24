package com.compliance_copilot.core_java.model.dto;

import java.math.BigDecimal;

import com.compliance_copilot.core_java.enums.Severity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record PolicyRule(
    @NotBlank
    @Pattern(regexp = "^[A-Z]+-\\d{3,}$")
    String ruleId,

    @NotBlank
    String name,

    @NotBlank
    String description,

    @NotNull
    Severity severity,

    @Nullable
    @DecimalMin(value="0.0", inclusive=false)
    @Digits(integer = 18, fraction = 6)
    @JsonFormat(shape=Shape.STRING)
    BigDecimal thresholdAmount,

    boolean isActive
) {
    
}

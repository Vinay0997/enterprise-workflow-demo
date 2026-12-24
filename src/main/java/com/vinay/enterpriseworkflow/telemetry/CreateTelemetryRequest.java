package com.vinay.enterpriseworkflow.telemetry;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTelemetryRequest(
        @NotBlank @Size(max = 100) String deviceId,
        @NotBlank @Size(max = 80) String readingType,
        @NotNull @DecimalMin("-1000000") @DecimalMax("1000000") BigDecimal value,
        @NotBlank @Size(max = 20) String unit
) {
}

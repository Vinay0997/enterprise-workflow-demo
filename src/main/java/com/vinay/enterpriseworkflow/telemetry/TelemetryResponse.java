package com.vinay.enterpriseworkflow.telemetry;

import java.math.BigDecimal;
import java.time.Instant;

public record TelemetryResponse(
        Long id,
        String deviceId,
        String readingType,
        BigDecimal value,
        String unit,
        Instant recordedAt
) {
    public static TelemetryResponse from(TelemetryRecord reading) {
        return new TelemetryResponse(reading.getId(), reading.getDeviceId(), reading.getReadingType(),
                reading.getValue(), reading.getUnit(), reading.getRecordedAt());
    }
}

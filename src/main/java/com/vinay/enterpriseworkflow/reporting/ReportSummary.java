package com.vinay.enterpriseworkflow.reporting;

import com.vinay.enterpriseworkflow.intake.DocumentStatus;

import java.util.Map;

public record ReportSummary(
        long totalDocuments,
        Map<DocumentStatus, Long> documentsByStatus,
        long totalTelemetryReadings,
        Map<String, Long> readingsByDevice
) {
}

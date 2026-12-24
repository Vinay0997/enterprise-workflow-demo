package com.vinay.enterpriseworkflow.reporting;

import com.vinay.enterpriseworkflow.intake.DocumentRepository;
import com.vinay.enterpriseworkflow.intake.DocumentStatus;
import com.vinay.enterpriseworkflow.telemetry.TelemetryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ReportService {
    private final DocumentRepository documentRepository;
    private final TelemetryRepository telemetryRepository;

    public ReportService(DocumentRepository documentRepository, TelemetryRepository telemetryRepository) {
        this.documentRepository = documentRepository;
        this.telemetryRepository = telemetryRepository;
    }

    @Transactional(readOnly = true)
    public ReportSummary getSummary() {
        Map<DocumentStatus, Long> documentsByStatus = new EnumMap<>(DocumentStatus.class);
        for (DocumentStatus status : DocumentStatus.values()) {
            documentsByStatus.put(status, documentRepository.countByStatus(status));
        }

        Map<String, Long> readingsByDevice = new LinkedHashMap<>();
        for (String deviceId : telemetryRepository.findDistinctDeviceIds()) {
            readingsByDevice.put(deviceId, telemetryRepository.countByDeviceId(deviceId));
        }

        return new ReportSummary(documentRepository.count(), documentsByStatus,
                telemetryRepository.count(), readingsByDevice);
    }
}

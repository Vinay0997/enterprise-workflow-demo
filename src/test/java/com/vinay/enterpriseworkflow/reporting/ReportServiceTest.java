package com.vinay.enterpriseworkflow.reporting;

import com.vinay.enterpriseworkflow.intake.DocumentRepository;
import com.vinay.enterpriseworkflow.intake.DocumentStatus;
import com.vinay.enterpriseworkflow.telemetry.TelemetryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {
    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private TelemetryRepository telemetryRepository;

    private ReportService service;

    @BeforeEach
    void setUp() {
        service = new ReportService(documentRepository, telemetryRepository);
    }

    @Test
    void summaryCombinesDocumentAndTelemetryCounts() {
        when(documentRepository.count()).thenReturn(3L);
        when(documentRepository.countByStatus(any(DocumentStatus.class))).thenAnswer(invocation -> {
            DocumentStatus status = invocation.getArgument(0);
            return switch (status) {
                case RECEIVED -> 2L;
                case APPROVED -> 1L;
                default -> 0L;
            };
        });
        when(telemetryRepository.count()).thenReturn(4L);
        when(telemetryRepository.findDistinctDeviceIds()).thenReturn(List.of("US-100", "US-200"));
        when(telemetryRepository.countByDeviceId("US-100")).thenReturn(3L);
        when(telemetryRepository.countByDeviceId("US-200")).thenReturn(1L);

        ReportSummary summary = service.getSummary();

        assertEquals(3L, summary.totalDocuments());
        assertEquals(2L, summary.documentsByStatus().get(DocumentStatus.RECEIVED));
        assertEquals(1L, summary.documentsByStatus().get(DocumentStatus.APPROVED));
        assertEquals(4L, summary.totalTelemetryReadings());
        assertEquals(3L, summary.readingsByDevice().get("US-100"));
        assertEquals(1L, summary.readingsByDevice().get("US-200"));
    }
}

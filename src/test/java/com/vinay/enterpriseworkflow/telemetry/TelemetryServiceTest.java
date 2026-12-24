package com.vinay.enterpriseworkflow.telemetry;

import com.vinay.enterpriseworkflow.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelemetryServiceTest {
    @Mock
    private TelemetryRepository repository;

    private TelemetryService service;

    @BeforeEach
    void setUp() {
        service = new TelemetryService(repository);
    }

    @Test
    void createTrimsTextAndStoresReading() {
        when(repository.save(any(TelemetryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TelemetryResponse response = service.create(new CreateTelemetryRequest(
                " US-100 ", " temperature ", new BigDecimal("36.7"), " C "));

        assertEquals("US-100", response.deviceId());
        assertEquals("temperature", response.readingType());
        assertEquals(new BigDecimal("36.7"), response.value());
        assertEquals("C", response.unit());
        verify(repository).save(any(TelemetryRecord.class));
    }

    @Test
    void getByIdThrowsWhenReadingIsMissing() {
        when(repository.findById(12L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(12L));
    }
}

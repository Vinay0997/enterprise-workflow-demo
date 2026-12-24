package com.vinay.enterpriseworkflow.telemetry;

import com.vinay.enterpriseworkflow.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TelemetryService {
    private final TelemetryRepository repository;

    public TelemetryService(TelemetryRepository repository) {
        this.repository = repository;
    }

    public TelemetryResponse create(CreateTelemetryRequest request) {
        TelemetryRecord reading = new TelemetryRecord(
                request.deviceId().trim(), request.readingType().trim(), request.value(), request.unit().trim());
        return TelemetryResponse.from(repository.save(reading));
    }

    @Transactional(readOnly = true)
    public TelemetryResponse getById(Long id) {
        TelemetryRecord reading = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Telemetry reading", id));
        return TelemetryResponse.from(reading);
    }

    @Transactional(readOnly = true)
    public Page<TelemetryResponse> listByDevice(String deviceId, Pageable pageable) {
        return repository.findByDeviceId(deviceId, pageable).map(TelemetryResponse::from);
    }
}

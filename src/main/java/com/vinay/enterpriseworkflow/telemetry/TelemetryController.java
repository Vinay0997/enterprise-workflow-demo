package com.vinay.enterpriseworkflow.telemetry;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {
    private final TelemetryService service;

    public TelemetryController(TelemetryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TelemetryResponse create(@Valid @RequestBody CreateTelemetryRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public TelemetryResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping
    public Page<TelemetryResponse> listByDevice(
            @RequestParam String deviceId,
            @PageableDefault(size = 50, sort = "recordedAt") Pageable pageable) {
        return service.listByDevice(deviceId, pageable);
    }
}

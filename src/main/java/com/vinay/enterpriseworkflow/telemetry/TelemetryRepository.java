package com.vinay.enterpriseworkflow.telemetry;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TelemetryRepository extends JpaRepository<TelemetryRecord, Long> {
    Page<TelemetryRecord> findByDeviceId(String deviceId, Pageable pageable);
    long countByDeviceId(String deviceId);

    @Query("select distinct reading.deviceId from TelemetryRecord reading order by reading.deviceId")
    List<String> findDistinctDeviceIds();
}

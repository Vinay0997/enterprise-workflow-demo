package com.vinay.enterpriseworkflow.telemetry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "telemetry_readings")
public class TelemetryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String deviceId;

    @Column(nullable = false, length = 80)
    private String readingType;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal value;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(nullable = false, updatable = false)
    private Instant recordedAt;

    protected TelemetryRecord() {
    }

    public TelemetryRecord(String deviceId, String readingType, BigDecimal value, String unit) {
        this.deviceId = deviceId;
        this.readingType = readingType;
        this.value = value;
        this.unit = unit;
    }

    @PrePersist
    void setRecordedAtIfMissing() {
        if (recordedAt == null) {
            recordedAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public String getReadingType() { return readingType; }
    public BigDecimal getValue() { return value; }
    public String getUnit() { return unit; }
    public Instant getRecordedAt() { return recordedAt; }
}

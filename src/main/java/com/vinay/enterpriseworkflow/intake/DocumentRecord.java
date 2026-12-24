package com.vinay.enterpriseworkflow.intake;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "documents")
public class DocumentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String fileName;

    @Column(nullable = false, length = 60)
    private String documentType;

    @Column(nullable = false, length = 180)
    private String submittedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DocumentStatus status;

    @Column(nullable = false, updatable = false)
    private Instant submittedAt;

    protected DocumentRecord() {
    }

    public DocumentRecord(String fileName, String documentType, String submittedBy) {
        this.fileName = fileName;
        this.documentType = documentType;
        this.submittedBy = submittedBy;
        this.status = DocumentStatus.RECEIVED;
    }

    @PrePersist
    void setSubmittedAtIfMissing() {
        if (submittedAt == null) {
            submittedAt = Instant.now();
        }
    }

    public void changeStatus(DocumentStatus status) {
        this.status = status;
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public String getDocumentType() { return documentType; }
    public String getSubmittedBy() { return submittedBy; }
    public DocumentStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
}

package com.vinay.enterpriseworkflow.intake;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<DocumentRecord, Long> {
    long countByStatus(DocumentStatus status);
}

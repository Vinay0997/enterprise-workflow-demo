package com.vinay.enterpriseworkflow.intake;

import java.time.Instant;

public record DocumentResponse(
        Long id,
        String fileName,
        String documentType,
        String submittedBy,
        DocumentStatus status,
        Instant submittedAt
) {
    public static DocumentResponse from(DocumentRecord document) {
        return new DocumentResponse(document.getId(), document.getFileName(), document.getDocumentType(),
                document.getSubmittedBy(), document.getStatus(), document.getSubmittedAt());
    }
}

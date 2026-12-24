package com.vinay.enterpriseworkflow.intake;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDocumentRequest(
        @NotBlank @Size(max = 180) String fileName,
        @NotBlank @Size(max = 60) String documentType,
        @NotBlank @Email @Size(max = 180) String submittedBy
) {
}

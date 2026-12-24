package com.vinay.enterpriseworkflow.intake;

import jakarta.validation.constraints.NotNull;

public record UpdateDocumentStatusRequest(@NotNull DocumentStatus status) {
}

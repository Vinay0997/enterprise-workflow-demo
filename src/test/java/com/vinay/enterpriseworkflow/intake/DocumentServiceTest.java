package com.vinay.enterpriseworkflow.intake;

import com.vinay.enterpriseworkflow.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {
    @Mock
    private DocumentRepository repository;

    private DocumentService service;

    @BeforeEach
    void setUp() {
        service = new DocumentService(repository);
    }

    @Test
    void createTrimsValuesAndStartsInReceivedStatus() {
        when(repository.save(any(DocumentRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DocumentResponse response = service.create(
                new CreateDocumentRequest(" claim.pdf ", " claim ", " demo@example.com "));

        assertEquals("claim.pdf", response.fileName());
        assertEquals("CLAIM", response.documentType());
        assertEquals("demo@example.com", response.submittedBy());
        assertEquals(DocumentStatus.RECEIVED, response.status());
        verify(repository).save(any(DocumentRecord.class));
    }

    @Test
    void updateStatusChangesExistingDocument() {
        DocumentRecord document = new DocumentRecord("claim.pdf", "CLAIM", "demo@example.com");
        when(repository.findById(7L)).thenReturn(Optional.of(document));
        when(repository.save(document)).thenReturn(document);

        DocumentResponse response = service.updateStatus(7L, DocumentStatus.PROCESSING);

        assertEquals(DocumentStatus.PROCESSING, response.status());
        verify(repository).findById(7L);
        verify(repository).save(document);
    }

    @Test
    void getByIdThrowsWhenDocumentIsMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(42L));
    }
}

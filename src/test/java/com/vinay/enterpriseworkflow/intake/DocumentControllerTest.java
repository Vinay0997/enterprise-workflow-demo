package com.vinay.enterpriseworkflow.intake;

import com.vinay.enterpriseworkflow.common.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentController.class)
@Import(ApiExceptionHandler.class)
class DocumentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DocumentService service;

    @Test
    void createReturnsCreatedDocument() throws Exception {
        when(service.create(any(CreateDocumentRequest.class))).thenReturn(new DocumentResponse(
                5L, "claim.pdf", "CLAIM", "demo@example.com", DocumentStatus.RECEIVED,
                Instant.parse("2026-01-10T12:00:00Z")));

        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fileName":"claim.pdf","documentType":"CLAIM","submittedBy":"demo@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    void createRejectsBlankFileName() throws Exception {
        mockMvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fileName":" ","documentType":"CLAIM","submittedBy":"demo@example.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Request validation failed"));

        verifyNoInteractions(service);
    }
}

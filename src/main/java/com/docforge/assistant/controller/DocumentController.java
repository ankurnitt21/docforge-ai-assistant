package com.docforge.assistant.controller;

import com.docforge.assistant.dto.DocumentResponse;
import com.docforge.assistant.entity.DocumentEntity;
import com.docforge.assistant.repository.DocumentRepository;
import com.docforge.assistant.service.DocumentIngestionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentIngestionService documentIngestionService;
    private final DocumentRepository documentRepository;

    public DocumentController(DocumentIngestionService documentIngestionService, DocumentRepository documentRepository) {
        this.documentIngestionService = documentIngestionService;
        this.documentRepository = documentRepository;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse upload(@RequestParam("file") MultipartFile file) {
        return documentIngestionService.ingest(file);
    }

    @GetMapping
    public List<DocumentResponse> listDocuments() {
        return documentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private DocumentResponse toResponse(DocumentEntity entity) {
        return new DocumentResponse(
                entity.getId(),
                entity.getFileName(),
                entity.getContentType(),
                entity.getSourceType().name(),
                entity.getChunkCount(),
                "Document available"
        );
    }
}

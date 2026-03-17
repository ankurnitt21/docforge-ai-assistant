package com.docforge.assistant.service.impl;

import com.docforge.assistant.dto.DocumentResponse;
import com.docforge.assistant.entity.DocumentEntity;
import com.docforge.assistant.entity.SourceType;
import com.docforge.assistant.exception.DocumentProcessingException;
import com.docforge.assistant.repository.ChunkEmbeddingPayload;
import com.docforge.assistant.repository.DocumentChunkVectorRepository;
import com.docforge.assistant.repository.DocumentRepository;
import com.docforge.assistant.service.DocumentIngestionService;
import com.docforge.assistant.service.EmbeddingService;
import com.docforge.assistant.service.TextChunkingService;
import com.docforge.assistant.service.TextExtractionService;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import jakarta.persistence.EntityManager;

@Service
public class DocumentIngestionServiceImpl implements DocumentIngestionService {

    private final DocumentRepository documentRepository;
    private final TextExtractionService textExtractionService;
    private final TextChunkingService textChunkingService;
    private final EmbeddingService embeddingService;
    private final DocumentChunkVectorRepository documentChunkVectorRepository;
    private final EntityManager entityManager;

    public DocumentIngestionServiceImpl(
            DocumentRepository documentRepository,
            TextExtractionService textExtractionService,
            TextChunkingService textChunkingService,
            EmbeddingService embeddingService,
            DocumentChunkVectorRepository documentChunkVectorRepository,
            EntityManager entityManager
    ) {
        this.documentRepository = documentRepository;
        this.textExtractionService = textExtractionService;
        this.textChunkingService = textChunkingService;
        this.embeddingService = embeddingService;
        this.documentChunkVectorRepository = documentChunkVectorRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public DocumentResponse ingest(MultipartFile file) {
        validate(file);

        byte[] bytes = readBytes(file);
        String checksum = checksum(bytes);

        return documentRepository.findByChecksum(checksum)
                .map(existing -> new DocumentResponse(
                        existing.getId(),
                        existing.getFileName(),
                        existing.getContentType(),
                        existing.getSourceType().name(),
                        existing.getChunkCount(),
                        "Duplicate document detected. Reusing existing embeddings"
                ))
                .orElseGet(() -> processNewDocument(file, checksum));
    }

    private DocumentResponse processNewDocument(MultipartFile file, String checksum) {
        String extractedText = textExtractionService.extract(file);
        List<String> chunks = textChunkingService.split(extractedText);
        List<List<Float>> embeddings = embeddingService.embedAll(chunks);

        DocumentEntity entity = new DocumentEntity();
        entity.setId(UUID.randomUUID());
        entity.setFileName(resolveFileName(file));
        entity.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        entity.setChecksum(checksum);
        entity.setSourceType(resolveSourceType(file));
        entity.setChunkCount(chunks.size());
        documentRepository.save(entity);
        // Flush to ensure the document is persisted before saving chunks
        entityManager.flush();

        List<ChunkEmbeddingPayload> payloads = new ArrayList<>(chunks.size());
        for (int index = 0; index < chunks.size(); index++) {
            payloads.add(new ChunkEmbeddingPayload(index, chunks.get(index), embeddings.get(index)));
        }
        documentChunkVectorRepository.saveChunks(entity.getId(), payloads);

        return new DocumentResponse(
                entity.getId(),
                entity.getFileName(),
                entity.getContentType(),
                entity.getSourceType().name(),
                entity.getChunkCount(),
                "Document ingested and embedded successfully"
        );
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new DocumentProcessingException("A non-empty PDF or text file is required");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!(name.endsWith(".pdf") || name.endsWith(".txt") || name.endsWith(".md"))) {
            throw new DocumentProcessingException("Only PDF, TXT, and MD documents are supported");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new DocumentProcessingException("Failed to read uploaded file", exception);
        }
    }

    private String checksum(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException exception) {
            throw new DocumentProcessingException("SHA-256 is not available", exception);
        }
    }

    private SourceType resolveSourceType(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        return name.endsWith(".pdf") ? SourceType.PDF : SourceType.TEXT;
    }

    private String resolveFileName(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        return (fileName == null || fileName.isBlank()) ? "uploaded-document" : fileName;
    }
}

package com.docforge.assistant.service.impl;

import com.docforge.assistant.config.AiProperties;
import com.docforge.assistant.dto.RetrievedChunkResponse;
import com.docforge.assistant.dto.SearchRequest;
import com.docforge.assistant.dto.SearchResponse;
import com.docforge.assistant.service.EmbeddingService;
import com.docforge.assistant.service.SemanticSearchService;
import com.docforge.assistant.repository.DocumentChunkVectorRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SemanticSearchServiceImpl implements SemanticSearchService {

    private final EmbeddingService embeddingService;
    private final DocumentChunkVectorRepository documentChunkVectorRepository;
    private final AiProperties properties;

    public SemanticSearchServiceImpl(
            EmbeddingService embeddingService,
            DocumentChunkVectorRepository documentChunkVectorRepository,
            AiProperties properties
    ) {
        this.embeddingService = embeddingService;
        this.documentChunkVectorRepository = documentChunkVectorRepository;
        this.properties = properties;
    }

    @Override
    public SearchResponse search(SearchRequest request) {
        return new SearchResponse(request.query(), search(request.query(), request.topK()));
    }

    @Override
    public List<RetrievedChunkResponse> search(String query, Integer topK) {
        int effectiveTopK = topK == null ? properties.getIngestion().getDefaultTopK() : topK;
        List<Float> embedding = embeddingService.embedQuery(query);
        return documentChunkVectorRepository.semanticSearch(embedding, effectiveTopK);
    }
}

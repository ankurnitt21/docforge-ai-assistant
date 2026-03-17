package com.docforge.assistant.service.impl;

import com.docforge.assistant.exception.DocumentProcessingException;
import com.docforge.assistant.service.EmbeddingService;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingServiceImpl(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public List<List<Float>> embedAll(List<String> texts) {
        try {
            if (texts == null || texts.isEmpty()) {
                throw new DocumentProcessingException("No text chunks to embed");
            }
            System.out.println("[DEBUG] Embedding " + texts.size() + " chunks with OpenAI");
            List<TextSegment> segments = texts.stream().map(TextSegment::from).toList();
            Response<List<Embedding>> response = embeddingModel.embedAll(segments);
            System.out.println("[DEBUG] Successfully embedded " + response.content().size() + " chunks");
            return response.content().stream()
                    .map(Embedding::vectorAsList)
                    .toList();
        } catch (Exception exception) {
            String errorMsg = exception.getMessage() != null ? exception.getMessage() : exception.getClass().getSimpleName();
            System.err.println("[ERROR] Embedding failed: " + errorMsg);
            exception.printStackTrace();
            throw new DocumentProcessingException("Failed to generate embeddings: " + errorMsg, exception);
        }
    }

    @Override
    public List<Float> embedQuery(String query) {
        try {
            System.out.println("[DEBUG] Embedding query with OpenAI");
            return embeddingModel.embed(query).content().vectorAsList();
        } catch (Exception exception) {
            String errorMsg = exception.getMessage() != null ? exception.getMessage() : exception.getClass().getSimpleName();
            System.err.println("[ERROR] Query embedding failed: " + errorMsg);
            exception.printStackTrace();
            throw new DocumentProcessingException("Failed to generate query embedding: " + errorMsg, exception);
        }
    }
}

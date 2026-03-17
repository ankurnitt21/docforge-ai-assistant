package com.docforge.assistant.service.impl;

import com.docforge.assistant.config.AiProperties;
import com.docforge.assistant.exception.DocumentProcessingException;
import com.docforge.assistant.service.TextChunkingService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TextChunkingServiceImpl implements TextChunkingService {

    private final AiProperties properties;

    public TextChunkingServiceImpl(AiProperties properties) {
        this.properties = properties;
    }

    @Override
    public List<String> split(String text) {
        String normalized = text == null ? "" : text.replace("\r", "").trim();
        if (normalized.isBlank()) {
            throw new DocumentProcessingException("Extracted document text is empty");
        }

        int chunkSize = properties.getIngestion().getChunkSize();
        int overlap = properties.getIngestion().getChunkOverlap();
        List<String> chunks = new ArrayList<>();

        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + chunkSize);
            if (end < normalized.length()) {
                int lastWhitespace = normalized.lastIndexOf(' ', end);
                if (lastWhitespace > start + (chunkSize / 2)) {
                    end = lastWhitespace;
                }
            }

            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end >= normalized.length()) {
                break;
            }
            start = Math.max(0, end - overlap);
        }

        if (chunks.isEmpty()) {
            throw new DocumentProcessingException("No valid chunks were produced from the document");
        }
        return chunks;
    }
}

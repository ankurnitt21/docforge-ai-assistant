package com.docforge.assistant.dto;

import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RetrievedChunkResponse(
        UUID documentId,
        String documentName,
        int chunkIndex,
        String chunkText,
        double score
) {
    public String getChunkSummary() {
        // Return first 60 characters of chunk as a summary
        if (chunkText == null || chunkText.isEmpty()) {
            return "Section " + (chunkIndex + 1);
        }
        String summary = chunkText.replaceAll("\\n", " ").trim();
        if (summary.length() > 60) {
            summary = summary.substring(0, 60).trim() + "...";
        }
        return summary;
    }
}

package com.docforge.assistant.dto;

import java.util.UUID;

public record DocumentResponse(
        UUID documentId,
        String fileName,
        String contentType,
        String sourceType,
        int chunkCount,
        String message
) {
}

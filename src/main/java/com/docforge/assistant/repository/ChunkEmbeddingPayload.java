package com.docforge.assistant.repository;

import java.util.List;

public record ChunkEmbeddingPayload(
        int chunkIndex,
        String chunkText,
        List<Float> embedding
) {
}

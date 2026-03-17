package com.docforge.assistant.dto;

import java.util.List;

public record SearchResponse(
        String query,
        List<RetrievedChunkResponse> matches
) {
}

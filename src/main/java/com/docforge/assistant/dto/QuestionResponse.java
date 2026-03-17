package com.docforge.assistant.dto;

import java.util.List;

public record QuestionResponse(
        String question,
        String answer,
        List<RetrievedChunkResponse> retrievedContext
) {
}

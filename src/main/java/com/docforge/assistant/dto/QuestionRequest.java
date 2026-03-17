package com.docforge.assistant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record QuestionRequest(
        @NotBlank String question,
        @Min(1) Integer topK
) {
}

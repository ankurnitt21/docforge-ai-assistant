package com.docforge.assistant.service.impl;

import com.docforge.assistant.dto.QuestionRequest;
import com.docforge.assistant.dto.QuestionResponse;
import com.docforge.assistant.dto.RetrievedChunkResponse;
import com.docforge.assistant.service.QuestionAnsweringService;
import com.docforge.assistant.service.SemanticSearchService;
import dev.langchain4j.model.chat.ChatModel;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class QuestionAnsweringServiceImpl implements QuestionAnsweringService {

    private final SemanticSearchService semanticSearchService;
    private final ChatModel chatLanguageModel;

    public QuestionAnsweringServiceImpl(SemanticSearchService semanticSearchService, ChatModel chatLanguageModel) {
        this.semanticSearchService = semanticSearchService;
        this.chatLanguageModel = chatLanguageModel;
    }

    @Override
    public QuestionResponse ask(QuestionRequest request) {
        List<RetrievedChunkResponse> context = semanticSearchService.search(request.question(), request.topK());
        String prompt = buildPrompt(request.question(), context);
        String answer = chatLanguageModel.chat(prompt);
        return new QuestionResponse(request.question(), answer, context);
    }

    private String buildPrompt(String question, List<RetrievedChunkResponse> context) {
        StringBuilder builder = new StringBuilder();
        builder.append("You are an enterprise document assistant. Use only the supplied context. ");
        builder.append("If the answer is not supported by the context, say that the answer is not present in the indexed documents.\n\n");
        builder.append("Question:\n").append(question).append("\n\n");
        builder.append("Retrieved context:\n");

        for (RetrievedChunkResponse chunk : context) {
            builder.append("- Document: ")
                    .append(chunk.documentName())
                    .append(" | Chunk: ")
                    .append(chunk.chunkIndex())
                    .append("\n")
                    .append(chunk.chunkText())
                    .append("\n\n");
        }

        builder.append("Answer with a concise response, followed by a short bullet list of supporting evidence.");
        return builder.toString();
    }
}

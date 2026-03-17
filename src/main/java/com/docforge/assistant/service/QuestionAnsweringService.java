package com.docforge.assistant.service;

import com.docforge.assistant.dto.QuestionRequest;
import com.docforge.assistant.dto.QuestionResponse;

public interface QuestionAnsweringService {

    QuestionResponse ask(QuestionRequest request);
}

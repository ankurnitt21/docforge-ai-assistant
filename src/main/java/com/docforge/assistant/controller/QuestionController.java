package com.docforge.assistant.controller;

import com.docforge.assistant.dto.QuestionRequest;
import com.docforge.assistant.dto.QuestionResponse;
import com.docforge.assistant.service.QuestionAnsweringService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionAnsweringService questionAnsweringService;

    public QuestionController(QuestionAnsweringService questionAnsweringService) {
        this.questionAnsweringService = questionAnsweringService;
    }

    @PostMapping("/ask")
    public QuestionResponse ask(@Valid @RequestBody QuestionRequest request) {
        return questionAnsweringService.ask(request);
    }
}

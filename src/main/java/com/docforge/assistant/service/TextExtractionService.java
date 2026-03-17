package com.docforge.assistant.service;

import org.springframework.web.multipart.MultipartFile;

public interface TextExtractionService {

    String extract(MultipartFile file);
}

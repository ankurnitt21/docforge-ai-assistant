package com.docforge.assistant.service;

import com.docforge.assistant.dto.DocumentResponse;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentIngestionService {

    DocumentResponse ingest(MultipartFile file);
}

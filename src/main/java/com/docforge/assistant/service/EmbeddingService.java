package com.docforge.assistant.service;

import java.util.List;

public interface EmbeddingService {

    List<List<Float>> embedAll(List<String> texts);

    List<Float> embedQuery(String query);
}

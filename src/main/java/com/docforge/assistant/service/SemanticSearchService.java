package com.docforge.assistant.service;

import com.docforge.assistant.dto.RetrievedChunkResponse;
import com.docforge.assistant.dto.SearchRequest;
import com.docforge.assistant.dto.SearchResponse;
import java.util.List;

public interface SemanticSearchService {

    SearchResponse search(SearchRequest request);

    List<RetrievedChunkResponse> search(String query, Integer topK);
}

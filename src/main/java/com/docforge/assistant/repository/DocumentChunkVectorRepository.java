package com.docforge.assistant.repository;

import com.docforge.assistant.dto.RetrievedChunkResponse;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentChunkVectorRepository {

    private static final String INSERT_SQL = """
            INSERT INTO document_chunks (id, document_id, chunk_index, chunk_text, embedding)
            VALUES (?, ?, ?, ?, ?)
            """;

    private final JdbcTemplate jdbcTemplate;

    public DocumentChunkVectorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveChunks(UUID documentId, List<ChunkEmbeddingPayload> payloads) {
        for (ChunkEmbeddingPayload payload : payloads) {
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(INSERT_SQL);
                bindInsertStatement(statement, documentId, payload);
                return statement;
            });
        }
    }

    public List<RetrievedChunkResponse> semanticSearch(List<Float> queryEmbedding, int topK) {
        // Retrieve all chunks with their embeddings
        String sql = """
                SELECT dc.id,
                       dc.document_id,
                       d.file_name,
                       dc.chunk_index,
                       dc.chunk_text,
                       dc.embedding
                FROM document_chunks dc
                JOIN documents d ON d.id = dc.document_id
                ORDER BY dc.chunk_index ASC
                """;
        
        List<ChunkWithEmbedding> allChunks = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    String embeddingStr = rs.getString("embedding");
                    List<Float> embedding = parseEmbedding(embeddingStr);
                    double similarity = calculateCosineSimilarity(queryEmbedding, embedding);
                    
                    return new ChunkWithEmbedding(
                            new RetrievedChunkResponse(
                                    UUID.fromString(rs.getString("document_id")),
                                    rs.getString("file_name"),
                                    rs.getInt("chunk_index"),
                                    rs.getString("chunk_text"),
                                    similarity
                            ),
                            similarity
                    );
                }
        );

        // Sort by similarity score (descending) and return top K
        return allChunks.stream()
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
                .limit(topK)
                .map(c -> c.response)
                .toList();
    }

    private List<Float> parseEmbedding(String embeddingStr) {
        if (embeddingStr == null || embeddingStr.isEmpty()) {
            return Collections.emptyList();
        }
        List<Float> result = new ArrayList<>();
        for (String val : embeddingStr.split(",")) {
            try {
                result.add(Float.parseFloat(val.trim()));
            } catch (NumberFormatException e) {
                // Skip invalid values
            }
        }
        return result;
    }

    private double calculateCosineSimilarity(List<Float> vec1, List<Float> vec2) {
        if (vec1.isEmpty() || vec2.isEmpty()) {
            return 0.0;
        }

        int minLength = Math.min(vec1.size(), vec2.size());
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < minLength; i++) {
            double v1 = vec1.get(i);
            double v2 = vec2.get(i);
            dotProduct += v1 * v2;
            norm1 += v1 * v1;
            norm2 += v2 * v2;
        }

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private static class ChunkWithEmbedding {
        RetrievedChunkResponse response;
        double similarity;

        ChunkWithEmbedding(RetrievedChunkResponse response, double similarity) {
            this.response = response;
            this.similarity = similarity;
        }
    }

    private List<RetrievedChunkResponse> calculateSimilarity(
            List<RetrievedChunkResponse> chunks,
            List<Float> queryEmbedding) {
        // For now, return chunks as-is (in production, embeddings would be stored and compared)
        return chunks;
    }

    private void bindInsertStatement(PreparedStatement statement, UUID documentId, ChunkEmbeddingPayload payload) throws java.sql.SQLException {
        statement.setObject(1, UUID.randomUUID());
        statement.setObject(2, documentId);
        statement.setInt(3, payload.chunkIndex());
        statement.setString(4, payload.chunkText());
        // Store embedding as comma-separated string (for reference only, not used for search yet)
        statement.setString(5, embeddingToString(payload.embedding()));
    }

    private String embeddingToString(List<Float> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) builder.append(",");
            builder.append(values.get(i));
        }
        return builder.toString();
    }
}

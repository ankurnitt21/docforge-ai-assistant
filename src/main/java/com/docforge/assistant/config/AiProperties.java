package com.docforge.assistant.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "assistant.ai.openai")
public class AiProperties {

    @NotBlank(message = "API key must be configured")
    private String apiKey;

    @NotBlank
    private String chatModel;

    @NotBlank
    private String embeddingModel;

    private double temperature = 0.2;
    
    private final Ingestion ingestion = new Ingestion();

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        System.out.println("DEBUG: Setting API key in AiProperties: " + maskApiKey(apiKey));
        this.apiKey = apiKey;
    }

    public String getChatModel() {
        return chatModel;
    }

    public void setChatModel(String chatModel) {
        System.out.println("DEBUG: Setting chat model: " + chatModel);
        this.chatModel = chatModel;
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public void setEmbeddingModel(String embeddingModel) {
        System.out.println("DEBUG: Setting embedding model: " + embeddingModel);
        this.embeddingModel = embeddingModel;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
    
    public Ingestion getIngestion() {
        return ingestion;
    }
    
    private static String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.isEmpty()) {
            return "NULL/EMPTY";
        }
        if (apiKey.length() < 20) {
            return "***";
        }
        return apiKey.substring(0, 10) + "..." + apiKey.substring(apiKey.length() - 10);
    }

    public static class Ingestion {

        @Positive
        private int chunkSize = 1200;

        @Positive
        private int chunkOverlap = 200;

        @Positive
        private int defaultTopK = 5;

        public int getChunkSize() {
            return chunkSize;
        }

        public void setChunkSize(int chunkSize) {
            this.chunkSize = chunkSize;
        }

        public int getChunkOverlap() {
            return chunkOverlap;
        }

        public void setChunkOverlap(int chunkOverlap) {
            this.chunkOverlap = chunkOverlap;
        }

        public int getDefaultTopK() {
            return defaultTopK;
        }

        public void setDefaultTopK(int defaultTopK) {
            this.defaultTopK = defaultTopK;
        }
    }
}

package com.docforge.assistant.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfiguration {
    
    private static final Logger logger = LoggerFactory.getLogger(AiConfiguration.class);

    @Bean
    ChatModel chatLanguageModel(AiProperties properties) {
        String apiKey = properties.getApiKey();
        logger.info("Initializing ChatModel with API key: " + maskApiKey(apiKey));
        System.out.println("DEBUG: ChatModel API Key loaded: " + maskApiKey(apiKey));
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(properties.getChatModel())
                .temperature(properties.getTemperature())
                .build();
    }

    @Bean
    EmbeddingModel embeddingModel(AiProperties properties) {
        String apiKey = properties.getApiKey();
        logger.info("Initializing EmbeddingModel with API key: " + maskApiKey(apiKey));
        System.out.println("DEBUG: EmbeddingModel API Key loaded: " + maskApiKey(apiKey));
        return OpenAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName(properties.getEmbeddingModel())
                .build();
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
}

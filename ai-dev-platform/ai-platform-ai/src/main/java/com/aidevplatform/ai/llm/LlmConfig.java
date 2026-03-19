package com.aidevplatform.ai.llm;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Slf4j
@Configuration
public class LlmConfig {

    @Value("${ai.llm.api-key:}")
    private String apiKey;

    @Value("${ai.llm.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${ai.llm.model:gpt-4o}")
    private String modelName;

    @Value("${ai.llm.max-tokens:4096}")
    private int maxTokens;

    @Value("${ai.llm.temperature:0.3}")
    private double temperature;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        if (apiKey == null || apiKey.isBlank() || apiKey.startsWith("sk-your")) {
            log.warn("AI API Key 未配置，使用 Mock 模式。设置 AI_API_KEY 环境变量启用真实 LLM。");
            return new MockChatLanguageModel();
        }
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .maxTokens(maxTokens)
                .temperature(temperature)
                .timeout(Duration.ofSeconds(120))
                .maxRetries(3)
                .build();
    }
}

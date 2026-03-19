package com.aidevplatform.ai.llm;

import java.util.List;

/**
 * LLM 统一服务接口 — 屏蔽底层模型差异（OpenAI / Claude / DeepSeek）。
 */
public interface LlmService {

    String chat(String prompt);

    String chat(String systemPrompt, String userPrompt);

    String chatWithHistory(List<ChatMessage> messages);

    String chatStreaming(String prompt, StreamCallback callback);

    interface StreamCallback {
        void onToken(String token);
        void onComplete(String fullResponse);
        void onError(Throwable error);
    }
}

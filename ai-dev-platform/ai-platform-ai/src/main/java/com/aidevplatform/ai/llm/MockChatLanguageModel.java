package com.aidevplatform.ai.llm;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;

import java.util.List;

/**
 * Mock LLM 实现 — 在未配置真实 API Key 时提供降级响应，确保系统可正常启动和演示。
 */
public class MockChatLanguageModel implements ChatLanguageModel {

    @Override
    public Response<AiMessage> generate(List<ChatMessage> messages) {
        String lastMessage = messages.isEmpty() ? ""
                : messages.get(messages.size() - 1).toString();

        String response = "[Mock AI Response] 当前为演示模式，请配置 AI_API_KEY 环境变量启用真实 LLM。\n\n"
                + "收到输入: " + lastMessage.substring(0, Math.min(lastMessage.length(), 200));

        return Response.from(AiMessage.from(response));
    }
}

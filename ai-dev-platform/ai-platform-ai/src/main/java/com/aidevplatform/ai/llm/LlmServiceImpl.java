package com.aidevplatform.ai.llm;

import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.output.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * LLM 服务实现 — 基于 LangChain4j 统一接入，支持 OpenAI / Claude / DeepSeek 等多模型。
 * 通过切换 ChatLanguageModel 的 Bean 实现多模型无缝切换。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LlmServiceImpl implements LlmService {

    private final ChatLanguageModel chatModel;

    @Override
    public String chat(String prompt) {
        try {
            Response<AiMessage> response = chatModel.generate(UserMessage.from(prompt));
            return response.content().text();
        } catch (Exception e) {
            log.error("LLM调用失败", e);
            throw new BizException(ErrorCode.LLM_ERROR, e);
        }
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        try {
            Response<AiMessage> response = chatModel.generate(
                    SystemMessage.from(systemPrompt),
                    UserMessage.from(userPrompt)
            );
            return response.content().text();
        } catch (Exception e) {
            log.error("LLM调用失败", e);
            throw new BizException(ErrorCode.LLM_ERROR, e);
        }
    }

    @Override
    public String chatWithHistory(List<ChatMessage> messages) {
        try {
            List<dev.langchain4j.data.message.ChatMessage> langChainMessages = messages.stream()
                    .map(this::toLangChainMessage)
                    .collect(Collectors.toList());

            Response<AiMessage> response = chatModel.generate(langChainMessages);
            return response.content().text();
        } catch (Exception e) {
            log.error("LLM调用失败", e);
            throw new BizException(ErrorCode.LLM_ERROR, e);
        }
    }

    @Override
    public String chatStreaming(String prompt, StreamCallback callback) {
        try {
            String result = chat(prompt);
            callback.onComplete(result);
            return result;
        } catch (Exception e) {
            callback.onError(e);
            throw new BizException(ErrorCode.LLM_ERROR, e);
        }
    }

    private dev.langchain4j.data.message.ChatMessage toLangChainMessage(ChatMessage msg) {
        return switch (msg.getRole()) {
            case SYSTEM -> SystemMessage.from(msg.getContent());
            case USER -> UserMessage.from(msg.getContent());
            case ASSISTANT -> AiMessage.from(msg.getContent());
        };
    }
}

package com.aidevplatform.agent.definition;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AbstractAgent;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.ai.llm.LlmService;
import com.aidevplatform.ai.prompt.PromptTemplateEngine;
import com.aidevplatform.ai.rag.RagService;
import com.aidevplatform.common.enums.AgentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * CodeReview Agent：自动审查代码质量、安全问题、性能问题，并提供修复建议。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CodeReviewAgent extends AbstractAgent {

    private final LlmService llmService;
    private final PromptTemplateEngine promptEngine;
    private final RagService ragService;

    @Override
    public AgentType getType() {
        return AgentType.CODE_REVIEW;
    }

    @Override
    protected AgentResult doExecute(AgentContext context) {
        String ragContext = ragService.retrieve("编码规范,安全规范,性能最佳实践", 5);

        String prompt = promptEngine.render("code_review_agent", Map.of(
                "code", context.getGeneratedCode(),
                "rag_context", ragContext
        ));

        String reviewResult = llmService.chat(prompt);
        context.setReviewResult(reviewResult);

        return AgentResult.success(reviewResult, Map.of("type", "code_review"));
    }
}

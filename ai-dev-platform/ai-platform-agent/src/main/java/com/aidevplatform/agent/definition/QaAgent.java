package com.aidevplatform.agent.definition;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AbstractAgent;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.ai.llm.LlmService;
import com.aidevplatform.ai.prompt.PromptTemplateEngine;
import com.aidevplatform.common.enums.AgentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * QA Agent：根据代码和技术方案自动生成单元测试、接口测试、集成测试。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QaAgent extends AbstractAgent {

    private final LlmService llmService;
    private final PromptTemplateEngine promptEngine;

    @Override
    public AgentType getType() {
        return AgentType.QA;
    }

    @Override
    protected AgentResult doExecute(AgentContext context) {
        String prompt = promptEngine.render("qa_agent_test", Map.of(
                "code", context.getGeneratedCode(),
                "tech_design", context.getTechDesignContent() != null ? context.getTechDesignContent() : "",
                "review_result", context.getReviewResult() != null ? context.getReviewResult() : ""
        ));

        String testResult = llmService.chat(prompt);
        context.setTestResult(testResult);

        return AgentResult.success(testResult, Map.of("type", "test_generation"));
    }
}

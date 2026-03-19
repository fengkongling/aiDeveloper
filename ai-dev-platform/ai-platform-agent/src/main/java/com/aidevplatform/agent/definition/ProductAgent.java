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
 * 产品经理 Agent：根据需求输入生成 PRD 文档。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductAgent extends AbstractAgent {

    private final LlmService llmService;
    private final PromptTemplateEngine promptEngine;
    private final RagService ragService;

    @Override
    public AgentType getType() {
        return AgentType.PRODUCT;
    }

    @Override
    protected AgentResult doExecute(AgentContext context) {
        String ragContext = ragService.retrieve("PRD模板,产品规范", 5);

        String prompt = promptEngine.render("product_agent_prd", Map.of(
                "requirement", context.getRequirementText(),
                "rag_context", ragContext
        ));

        String prdContent = llmService.chat(prompt);
        context.setPrdContent(prdContent);

        return AgentResult.success(prdContent, Map.of("type", "prd"));
    }
}

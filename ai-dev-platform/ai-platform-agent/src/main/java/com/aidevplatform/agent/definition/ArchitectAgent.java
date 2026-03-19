package com.aidevplatform.agent.definition;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AbstractAgent;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.ai.llm.LlmService;
import com.aidevplatform.ai.prompt.PromptTemplateEngine;
import com.aidevplatform.ai.rag.RagService;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 架构师 Agent：根据 PRD 生成技术方案（架构图、数据库设计、API接口、技术选型）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ArchitectAgent extends AbstractAgent {

    private final LlmService llmService;
    private final PromptTemplateEngine promptEngine;
    private final RagService ragService;

    @Override
    public AgentType getType() {
        return AgentType.ARCHITECT;
    }

    @Override
    protected void validate(AgentContext context) {
        super.validate(context);
        if (context.getPrdContent() == null || context.getPrdContent().isBlank()) {
            throw new BizException(ErrorCode.AGENT_PHASE_INVALID, "PRD内容为空，无法进行技术方案设计");
        }
    }

    @Override
    protected AgentResult doExecute(AgentContext context) {
        String ragContext = ragService.retrieve("技术架构规范,API设计规范,数据库设计规范", 5);

        String prompt = promptEngine.render("architect_agent_design", Map.of(
                "prd", context.getPrdContent(),
                "rag_context", ragContext
        ));

        String techDesign = llmService.chat(prompt);
        context.setTechDesignContent(techDesign);

        return AgentResult.success(techDesign, Map.of("type", "tech_design"));
    }
}

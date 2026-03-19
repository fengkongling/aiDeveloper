package com.aidevplatform.agent.definition;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AbstractAgent;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.ai.codeintel.CodeIntelligenceService;
import com.aidevplatform.ai.llm.LlmService;
import com.aidevplatform.ai.prompt.PromptTemplateEngine;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 开发 Agent：根据技术方案自动生成代码，结合代码智能引擎理解已有代码库。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeveloperAgent extends AbstractAgent {

    private final LlmService llmService;
    private final PromptTemplateEngine promptEngine;
    private final CodeIntelligenceService codeIntelService;

    @Override
    public AgentType getType() {
        return AgentType.DEVELOPER;
    }

    @Override
    protected void validate(AgentContext context) {
        super.validate(context);
        if (context.getTechDesignContent() == null || context.getTechDesignContent().isBlank()) {
            throw new BizException(ErrorCode.AGENT_PHASE_INVALID, "技术方案为空，无法生成代码");
        }
    }

    @Override
    protected AgentResult doExecute(AgentContext context) {
        String repoMap = codeIntelService.getRepoMap(context.getProjectId());
        String relevantCode = codeIntelService.retrieveRelevantCode(
                context.getProjectId(), context.getTechDesignContent());

        String prompt = promptEngine.render("developer_agent_code", Map.of(
                "tech_design", context.getTechDesignContent(),
                "repo_map", repoMap,
                "relevant_code", relevantCode
        ));

        String generatedCode = llmService.chat(prompt);
        context.setGeneratedCode(generatedCode);

        return AgentResult.success(generatedCode, Map.of("type", "code_generation"));
    }
}

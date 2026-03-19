package com.aidevplatform.api.controller;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.agent.orchestrator.PipelineOrchestrator;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.PrdDocument;
import com.aidevplatform.domain.entity.TechDesign;
import com.aidevplatform.domain.repository.PrdDocumentRepository;
import com.aidevplatform.domain.repository.AgentTaskRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 页面3：技术架构页面 — 系统架构图 / 数据库设计 / API接口 / 技术选型
 */
@Tag(name = "技术方案", description = "技术方案自动设计")
@RestController
@RequestMapping("/api/v1/tech-design")
@RequiredArgsConstructor
public class TechDesignController {

    private final PipelineOrchestrator orchestrator;
    private final PrdDocumentRepository prdDocumentRepository;

    @Operation(summary = "根据PRD生成技术方案")
    @PostMapping("/generate/{prdId}")
    public Result<String> generateTechDesign(@PathVariable Long prdId) {
        PrdDocument prd = prdDocumentRepository.selectById(prdId);
        if (prd == null) {
            return Result.fail(10002, "PRD不存在");
        }

        AgentContext context = AgentContext.builder()
                .projectId(prd.getProjectId())
                .requirementId(prd.getRequirementId())
                .prdContent(prd.getRawContent())
                .build();

        AgentResult result = orchestrator.executeSingleAgent(context, AgentType.ARCHITECT);

        if (result.isSuccess()) {
            return Result.ok(result.getOutput());
        }
        return Result.fail(20000, result.getErrorMessage());
    }
}

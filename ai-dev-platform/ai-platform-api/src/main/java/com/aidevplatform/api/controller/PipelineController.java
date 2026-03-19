package com.aidevplatform.api.controller;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.orchestrator.PipelineOrchestrator;
import com.aidevplatform.api.dto.request.StartPipelineRequest;
import com.aidevplatform.common.enums.PipelinePhase;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.Requirement;
import com.aidevplatform.domain.repository.RequirementRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 流水线总控接口 — 一键启动完整研发流水线：需求→PRD→架构→开发→CR→测试→部署
 */
@Tag(name = "流水线", description = "AI研发流水线管理")
@RestController
@RequestMapping("/api/v1/pipeline")
@RequiredArgsConstructor
public class PipelineController {

    private final PipelineOrchestrator orchestrator;
    private final RequirementRepository requirementRepository;

    @Operation(summary = "启动完整流水线")
    @PostMapping("/start")
    public Result<String> startPipeline(@Valid @RequestBody StartPipelineRequest request) {
        Requirement req = requirementRepository.selectById(request.getRequirementId());
        if (req == null) {
            return Result.fail(10002, "需求不存在");
        }

        AgentContext context = AgentContext.builder()
                .projectId(request.getProjectId())
                .requirementId(request.getRequirementId())
                .requirementText(String.format("业务背景: %s\n用户类型: %s\n功能描述: %s",
                        req.getBusinessBackground(), req.getUserType(), req.getFunctionDescription()))
                .build();

        if (request.getFromPhase() != null) {
            PipelinePhase fromPhase = PipelinePhase.valueOf(request.getFromPhase().toUpperCase());
            orchestrator.resumePipeline(context, fromPhase);
        } else {
            orchestrator.startPipeline(context);
        }

        return Result.ok("流水线已启动");
    }
}

package com.aidevplatform.api.controller;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.agent.orchestrator.PipelineOrchestrator;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.PrdDocument;
import com.aidevplatform.domain.entity.Requirement;
import com.aidevplatform.domain.repository.PrdDocumentRepository;
import com.aidevplatform.domain.repository.RequirementRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 页面2：PRD生成页面 — 产品背景 / 用户故事 / 功能列表 / 页面原型 / API设计 / 数据结构
 */
@Tag(name = "PRD管理", description = "PRD自动生成与管理")
@RestController
@RequestMapping("/api/v1/prd")
@RequiredArgsConstructor
public class PrdController {

    private final PipelineOrchestrator orchestrator;
    private final RequirementRepository requirementRepository;
    private final PrdDocumentRepository prdDocumentRepository;

    @Operation(summary = "根据需求生成PRD")
    @PostMapping("/generate/{requirementId}")
    public Result<String> generatePrd(@PathVariable Long requirementId) {
        Requirement req = requirementRepository.selectById(requirementId);
        if (req == null) {
            return Result.fail(10002, "需求不存在");
        }

        AgentContext context = AgentContext.builder()
                .projectId(req.getProjectId())
                .requirementId(requirementId)
                .requirementText(buildRequirementText(req))
                .build();

        AgentResult result = orchestrator.executeSingleAgent(context, AgentType.PRODUCT);

        if (result.isSuccess()) {
            PrdDocument prd = new PrdDocument();
            prd.setRequirementId(requirementId);
            prd.setProjectId(req.getProjectId());
            prd.setRawContent(result.getOutput());
            prd.setStatus("draft");
            prd.setVersion("1.0");
            prdDocumentRepository.insert(prd);
            return Result.ok(result.getOutput());
        }

        return Result.fail(20000, result.getErrorMessage());
    }

    @Operation(summary = "获取PRD详情")
    @GetMapping("/{id}")
    public Result<PrdDocument> getById(@PathVariable Long id) {
        return Result.ok(prdDocumentRepository.selectById(id));
    }

    @Operation(summary = "根据需求查询PRD")
    @GetMapping("/requirement/{requirementId}")
    public Result<PrdDocument> getByRequirement(@PathVariable Long requirementId) {
        return Result.ok(prdDocumentRepository.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PrdDocument>()
                        .eq(PrdDocument::getRequirementId, requirementId)
                        .orderByDesc(PrdDocument::getCreatedAt)
                        .last("LIMIT 1")));
    }

    private String buildRequirementText(Requirement req) {
        return String.format("业务背景: %s\n用户类型: %s\n功能描述: %s",
                req.getBusinessBackground(), req.getUserType(), req.getFunctionDescription());
    }
}

package com.aidevplatform.api.controller;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.agent.orchestrator.PipelineOrchestrator;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.CodeReviewRecord;
import com.aidevplatform.domain.repository.CodeReviewRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面5：Code Review 页面 — 代码问题 / 安全问题 / 性能问题 / AI自动修复
 */
@Tag(name = "代码审查", description = "AI自动Code Review")
@RestController
@RequestMapping("/api/v1/code-review")
@RequiredArgsConstructor
public class CodeReviewController {

    private final PipelineOrchestrator orchestrator;
    private final CodeReviewRepository codeReviewRepository;

    @Operation(summary = "AI代码审查")
    @PostMapping("/review")
    public Result<String> review(
            @RequestParam Long projectId,
            @RequestParam String code) {

        AgentContext context = AgentContext.builder()
                .projectId(projectId)
                .generatedCode(code)
                .build();

        AgentResult result = orchestrator.executeSingleAgent(context, AgentType.CODE_REVIEW);

        if (result.isSuccess()) {
            return Result.ok(result.getOutput());
        }
        return Result.fail(20000, result.getErrorMessage());
    }

    @Operation(summary = "查询项目审查记录")
    @GetMapping("/project/{projectId}")
    public Result<List<CodeReviewRecord>> listByProject(@PathVariable Long projectId) {
        return Result.ok(codeReviewRepository.selectList(
                new LambdaQueryWrapper<CodeReviewRecord>()
                        .eq(CodeReviewRecord::getProjectId, projectId)
                        .orderByDesc(CodeReviewRecord::getCreatedAt)));
    }
}

package com.aidevplatform.api.controller;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.agent.orchestrator.PipelineOrchestrator;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.CodeGeneration;
import com.aidevplatform.domain.repository.CodeGenerationRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面4：自动开发页面 — 代码生成 / 生成PR / 代码diff展示
 */
@Tag(name = "代码生成", description = "AI自动生成代码")
@RestController
@RequestMapping("/api/v1/code-generation")
@RequiredArgsConstructor
public class CodeGenerationController {

    private final PipelineOrchestrator orchestrator;
    private final CodeGenerationRepository codeGenerationRepository;

    @Operation(summary = "根据技术方案生成代码")
    @PostMapping("/generate")
    public Result<String> generate(
            @RequestParam Long projectId,
            @RequestParam Long requirementId,
            @RequestParam String techDesignContent) {

        AgentContext context = AgentContext.builder()
                .projectId(projectId)
                .requirementId(requirementId)
                .techDesignContent(techDesignContent)
                .build();

        AgentResult result = orchestrator.executeSingleAgent(context, AgentType.DEVELOPER);

        if (result.isSuccess()) {
            CodeGeneration codeGen = new CodeGeneration();
            codeGen.setProjectId(projectId);
            codeGen.setGeneratedCode(result.getOutput());
            codeGen.setStatus("generated");
            codeGenerationRepository.insert(codeGen);
            return Result.ok(result.getOutput());
        }
        return Result.fail(20000, result.getErrorMessage());
    }

    @Operation(summary = "查询项目代码生成记录")
    @GetMapping("/project/{projectId}")
    public Result<List<CodeGeneration>> listByProject(@PathVariable Long projectId) {
        return Result.ok(codeGenerationRepository.selectList(
                new LambdaQueryWrapper<CodeGeneration>()
                        .eq(CodeGeneration::getProjectId, projectId)
                        .orderByDesc(CodeGeneration::getCreatedAt)));
    }
}

package com.aidevplatform.api.controller;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.agent.orchestrator.PipelineOrchestrator;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.TestRecord;
import com.aidevplatform.domain.repository.TestRecordRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面6：自动测试页面 — 单元测试 / 接口测试 / 集成测试 自动生成
 */
@Tag(name = "自动测试", description = "AI自动生成测试用例")
@RestController
@RequestMapping("/api/v1/tests")
@RequiredArgsConstructor
public class TestController {

    private final PipelineOrchestrator orchestrator;
    private final TestRecordRepository testRecordRepository;

    @Operation(summary = "自动生成测试用例")
    @PostMapping("/generate")
    public Result<String> generateTests(
            @RequestParam Long projectId,
            @RequestParam String code) {

        AgentContext context = AgentContext.builder()
                .projectId(projectId)
                .generatedCode(code)
                .build();

        AgentResult result = orchestrator.executeSingleAgent(context, AgentType.QA);

        if (result.isSuccess()) {
            TestRecord record = new TestRecord();
            record.setProjectId(projectId);
            record.setTestType("unit,api,integration");
            record.setTestCode(result.getOutput());
            record.setStatus("generated");
            testRecordRepository.insert(record);
            return Result.ok(result.getOutput());
        }
        return Result.fail(20000, result.getErrorMessage());
    }

    @Operation(summary = "查询项目测试记录")
    @GetMapping("/project/{projectId}")
    public Result<List<TestRecord>> listByProject(@PathVariable Long projectId) {
        return Result.ok(testRecordRepository.selectList(
                new LambdaQueryWrapper<TestRecord>()
                        .eq(TestRecord::getProjectId, projectId)
                        .orderByDesc(TestRecord::getCreatedAt)));
    }
}

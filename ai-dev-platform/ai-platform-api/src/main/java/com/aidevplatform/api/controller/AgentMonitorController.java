package com.aidevplatform.api.controller;

import com.aidevplatform.api.dto.response.PipelineStatusResponse;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.AgentTask;
import com.aidevplatform.domain.entity.Pipeline;
import com.aidevplatform.domain.repository.AgentTaskRepository;
import com.aidevplatform.domain.repository.PipelineRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面8：Agent 监控页面 — Agent运行状态 / 任务执行日志
 */
@Tag(name = "Agent监控", description = "Agent运行状态与任务日志")
@RestController
@RequestMapping("/api/v1/monitor")
@RequiredArgsConstructor
public class AgentMonitorController {

    private final PipelineRepository pipelineRepository;
    private final AgentTaskRepository agentTaskRepository;

    @Operation(summary = "查询流水线状态")
    @GetMapping("/pipeline/{pipelineId}")
    public Result<PipelineStatusResponse> getPipelineStatus(@PathVariable Long pipelineId) {
        Pipeline pipeline = pipelineRepository.selectById(pipelineId);
        if (pipeline == null) {
            return Result.fail(10002, "流水线不存在");
        }

        List<AgentTask> tasks = agentTaskRepository.selectList(
                new LambdaQueryWrapper<AgentTask>()
                        .eq(AgentTask::getPipelineId, String.valueOf(pipelineId))
                        .orderByAsc(AgentTask::getCreatedAt));

        List<PipelineStatusResponse.AgentTaskStatus> taskStatuses = tasks.stream()
                .map(t -> PipelineStatusResponse.AgentTaskStatus.builder()
                        .agentType(t.getAgentType())
                        .phase(t.getPhase())
                        .status(t.getStatus())
                        .errorMessage(t.getErrorMessage())
                        .build())
                .toList();

        return Result.ok(PipelineStatusResponse.builder()
                .pipelineId(pipeline.getId())
                .currentPhase(pipeline.getCurrentPhase())
                .status(pipeline.getStatus())
                .startedAt(pipeline.getStartedAt())
                .completedAt(pipeline.getCompletedAt())
                .tasks(taskStatuses)
                .build());
    }

    @Operation(summary = "查询项目所有流水线")
    @GetMapping("/pipelines/{projectId}")
    public Result<List<Pipeline>> listPipelines(@PathVariable Long projectId) {
        return Result.ok(pipelineRepository.selectList(
                new LambdaQueryWrapper<Pipeline>()
                        .eq(Pipeline::getProjectId, projectId)
                        .orderByDesc(Pipeline::getCreatedAt)));
    }

    @Operation(summary = "查询Agent任务日志")
    @GetMapping("/tasks/{pipelineId}")
    public Result<List<AgentTask>> listTasks(@PathVariable Long pipelineId) {
        return Result.ok(agentTaskRepository.selectList(
                new LambdaQueryWrapper<AgentTask>()
                        .eq(AgentTask::getPipelineId, String.valueOf(pipelineId))
                        .orderByAsc(AgentTask::getCreatedAt)));
    }
}

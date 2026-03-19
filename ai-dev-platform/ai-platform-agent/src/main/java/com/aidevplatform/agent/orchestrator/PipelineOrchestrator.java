package com.aidevplatform.agent.orchestrator;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.Agent;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.enums.PipelinePhase;
import com.aidevplatform.common.enums.TaskStatus;
import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import com.aidevplatform.domain.entity.AgentTask;
import com.aidevplatform.domain.entity.Pipeline;
import com.aidevplatform.domain.repository.AgentTaskRepository;
import com.aidevplatform.domain.repository.PipelineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 流水线编排器 — 系统的"大脑"。
 * 按 需求→PRD→技术方案→代码→CR→测试→部署 的顺序依次调度各 Agent。
 * 支持断点续跑、失败重试、异步执行。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PipelineOrchestrator {

    private final AgentRegistry agentRegistry;
    private final PipelineRepository pipelineRepository;
    private final AgentTaskRepository agentTaskRepository;

    private static final LinkedHashMap<PipelinePhase, AgentType> PHASE_AGENT_MAP = new LinkedHashMap<>();

    static {
        PHASE_AGENT_MAP.put(PipelinePhase.PRD, AgentType.PRODUCT);
        PHASE_AGENT_MAP.put(PipelinePhase.ARCHITECTURE, AgentType.ARCHITECT);
        PHASE_AGENT_MAP.put(PipelinePhase.DEVELOPMENT, AgentType.DEVELOPER);
        PHASE_AGENT_MAP.put(PipelinePhase.CODE_REVIEW, AgentType.CODE_REVIEW);
        PHASE_AGENT_MAP.put(PipelinePhase.TESTING, AgentType.QA);
        PHASE_AGENT_MAP.put(PipelinePhase.DEPLOYMENT, AgentType.DEVOPS);
    }

    /**
     * 启动完整流水线：从需求开始，依次经过所有阶段
     */
    @Async("agentExecutor")
    public void startPipeline(AgentContext context) {
        Pipeline pipeline = createPipeline(context);
        context.setPipelineId(pipeline.getId());

        log.info("启动流水线 pipelineId={}, projectId={}", pipeline.getId(), context.getProjectId());

        for (Map.Entry<PipelinePhase, AgentType> entry : PHASE_AGENT_MAP.entrySet()) {
            PipelinePhase phase = entry.getKey();
            AgentType agentType = entry.getValue();

            context.withPhase(phase, agentType);
            updatePipelinePhase(pipeline, phase);

            AgentResult result = executeAgent(context, agentType, phase);

            if (!result.isSuccess()) {
                log.error("流水线在阶段 {} 失败: {}", phase.getName(), result.getErrorMessage());
                updatePipelineStatus(pipeline, TaskStatus.FAILED);
                return;
            }
        }

        updatePipelineStatus(pipeline, TaskStatus.SUCCESS);
        log.info("流水线执行完成 pipelineId={}", pipeline.getId());
    }

    /**
     * 从指定阶段开始继续执行（断点续跑）
     */
    @Async("agentExecutor")
    public void resumePipeline(AgentContext context, PipelinePhase fromPhase) {
        boolean started = false;
        for (Map.Entry<PipelinePhase, AgentType> entry : PHASE_AGENT_MAP.entrySet()) {
            if (!started && entry.getKey() == fromPhase) {
                started = true;
            }
            if (!started) continue;

            PipelinePhase phase = entry.getKey();
            AgentType agentType = entry.getValue();

            context.withPhase(phase, agentType);
            AgentResult result = executeAgent(context, agentType, phase);

            if (!result.isSuccess()) {
                log.error("流水线在阶段 {} 失败", phase.getName());
                return;
            }
        }
    }

    /**
     * 单独执行某个 Agent（用于单步调试或手动触发）
     */
    public AgentResult executeSingleAgent(AgentContext context, AgentType agentType) {
        PipelinePhase phase = PHASE_AGENT_MAP.entrySet().stream()
                .filter(e -> e.getValue() == agentType)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new BizException(ErrorCode.AGENT_PHASE_INVALID));

        context.withPhase(phase, agentType);
        return executeAgent(context, agentType, phase);
    }

    private AgentResult executeAgent(AgentContext context, AgentType agentType, PipelinePhase phase) {
        Agent agent = agentRegistry.getAgent(agentType);
        AgentTask task = createTask(context, agentType, phase);

        try {
            AgentResult result = agent.execute(context);

            task.setStatus(result.isSuccess() ? TaskStatus.SUCCESS.getCode() : TaskStatus.FAILED.getCode());
            task.setOutputPayload(result.getOutput());
            task.setErrorMessage(result.getErrorMessage());
            task.setCompletedAt(LocalDateTime.now());
            agentTaskRepository.updateById(task);

            return result;
        } catch (Exception e) {
            task.setStatus(TaskStatus.FAILED.getCode());
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(LocalDateTime.now());
            agentTaskRepository.updateById(task);
            return AgentResult.failure(e.getMessage());
        }
    }

    private Pipeline createPipeline(AgentContext context) {
        Pipeline pipeline = new Pipeline();
        pipeline.setProjectId(context.getProjectId());
        pipeline.setRequirementId(context.getRequirementId());
        pipeline.setCurrentPhase(PipelinePhase.REQUIREMENT.getCode());
        pipeline.setStatus(TaskStatus.RUNNING.getCode());
        pipeline.setStartedAt(LocalDateTime.now());
        pipeline.setTriggerType("auto");
        pipelineRepository.insert(pipeline);
        return pipeline;
    }

    private AgentTask createTask(AgentContext context, AgentType agentType, PipelinePhase phase) {
        AgentTask task = new AgentTask();
        task.setProjectId(context.getProjectId());
        task.setRequirementId(context.getRequirementId());
        task.setPipelineId(String.valueOf(context.getPipelineId()));
        task.setAgentType(agentType.getCode());
        task.setPhase(phase.getCode());
        task.setStatus(TaskStatus.RUNNING.getCode());
        task.setStartedAt(LocalDateTime.now());
        task.setRetryCount(0);
        task.setMaxRetries(3);
        agentTaskRepository.insert(task);
        return task;
    }

    private void updatePipelinePhase(Pipeline pipeline, PipelinePhase phase) {
        pipeline.setCurrentPhase(phase.getCode());
        pipelineRepository.updateById(pipeline);
    }

    private void updatePipelineStatus(Pipeline pipeline, TaskStatus status) {
        pipeline.setStatus(status.getCode());
        pipeline.setCompletedAt(LocalDateTime.now());
        pipelineRepository.updateById(pipeline);
    }
}

package com.aidevplatform.agent.context;

import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.enums.PipelinePhase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Agent 执行上下文，贯穿整条流水线，在各 Agent 之间传递数据。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentContext {

    private Long projectId;
    private Long requirementId;
    private Long pipelineId;
    private AgentType currentAgent;
    private PipelinePhase currentPhase;

    private String requirementText;
    private String prdContent;
    private String techDesignContent;
    private String generatedCode;
    private String reviewResult;
    private String testResult;
    private String deployResult;

    @Builder.Default
    private Map<String, Object> variables = new HashMap<>();

    public void setVariable(String key, Object value) {
        variables.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getVariable(String key, Class<T> type) {
        return (T) variables.get(key);
    }

    public AgentContext withPhase(PipelinePhase phase, AgentType agent) {
        this.currentPhase = phase;
        this.currentAgent = agent;
        return this;
    }
}

package com.aidevplatform.agent.orchestrator;

import com.aidevplatform.agent.core.Agent;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Agent 注册中心 — 基于 Spring IOC 自动发现并管理所有 Agent 实例。
 * 支持按 AgentType 路由到对应实现。
 */
@Component
public class AgentRegistry {

    private final Map<AgentType, Agent> agentMap;

    public AgentRegistry(List<Agent> agents) {
        this.agentMap = agents.stream()
                .collect(Collectors.toMap(Agent::getType, Function.identity()));
    }

    public Agent getAgent(AgentType type) {
        Agent agent = agentMap.get(type);
        if (agent == null) {
            throw new BizException(ErrorCode.AGENT_ERROR, "未找到Agent: " + type.getName());
        }
        return agent;
    }

    public boolean hasAgent(AgentType type) {
        return agentMap.containsKey(type);
    }
}

package com.aidevplatform.agent.core;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.common.enums.AgentType;

/**
 * Agent 顶层抽象接口 — 所有 Agent 的契约。
 * 采用策略模式，不同 AgentType 对应不同实现。
 */
public interface Agent {

    AgentType getType();

    AgentResult execute(AgentContext context);

    default boolean supports(AgentType type) {
        return getType() == type;
    }

    default int order() {
        return getType().ordinal();
    }
}

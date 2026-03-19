package com.aidevplatform.agent.core;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

/**
 * Agent 抽象基类 — 模板方法模式。
 * 封装了前置校验、执行、后置处理、异常处理的统一流程。
 */
@Slf4j
public abstract class AbstractAgent implements Agent {

    @Override
    public final AgentResult execute(AgentContext context) {
        long start = System.currentTimeMillis();
        String agentName = getType().getName();
        log.info("[{}] 开始执行, pipelineId={}, phase={}",
                agentName, context.getPipelineId(), context.getCurrentPhase());
        try {
            validate(context);
            AgentResult result = doExecute(context);
            result.setDurationMs(System.currentTimeMillis() - start);
            afterExecute(context, result);
            log.info("[{}] 执行完成, success={}, duration={}ms",
                    agentName, result.isSuccess(), result.getDurationMs());
            return result;
        } catch (BizException e) {
            log.error("[{}] 业务异常: {}", agentName, e.getMessage());
            return AgentResult.failure(e.getMessage());
        } catch (Exception e) {
            log.error("[{}] 系统异常", agentName, e);
            throw new BizException(ErrorCode.AGENT_ERROR, e);
        }
    }

    protected void validate(AgentContext context) {
        if (context.getProjectId() == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, "projectId不能为空");
        }
    }

    protected abstract AgentResult doExecute(AgentContext context);

    protected void afterExecute(AgentContext context, AgentResult result) {
        // 子类按需覆写
    }
}

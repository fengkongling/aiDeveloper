package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_agent_task")
public class AgentTask extends BaseEntity {

    private Long projectId;
    private Long requirementId;
    private String pipelineId;
    private String agentType;
    private String phase;
    private String status;
    private String inputPayload;
    private String outputPayload;
    private String errorMessage;
    private Integer retryCount;
    private Integer maxRetries;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long parentTaskId;
}

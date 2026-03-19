package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_pipeline")
public class Pipeline extends BaseEntity {

    private Long projectId;
    private Long requirementId;
    private String currentPhase;
    private String status;
    private String triggerType;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String executionLog;
}

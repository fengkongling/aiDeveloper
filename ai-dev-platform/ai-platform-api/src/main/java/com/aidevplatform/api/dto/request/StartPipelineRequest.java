package com.aidevplatform.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StartPipelineRequest {

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotNull(message = "需求ID不能为空")
    private Long requirementId;

    private String fromPhase;
}

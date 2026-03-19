package com.aidevplatform.devops.ci;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CiPipelineStatus {
    private String pipelineId;
    private String status;
    private String buildStage;
    private String testStage;
    private String deployStage;
    private String pipelineUrl;
    private Long durationMs;
}

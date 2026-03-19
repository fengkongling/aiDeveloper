package com.aidevplatform.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineStatusResponse {

    private Long pipelineId;
    private String currentPhase;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private List<AgentTaskStatus> tasks;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentTaskStatus {
        private String agentType;
        private String phase;
        private String status;
        private Long durationMs;
        private String errorMessage;
    }
}

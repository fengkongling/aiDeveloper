package com.aidevplatform.agent.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentResult {

    private boolean success;
    private String output;
    private String errorMessage;
    private Map<String, Object> metadata;
    private long durationMs;
    private LocalDateTime completedAt;
    private String nextPhasePayload;

    public static AgentResult success(String output) {
        return AgentResult.builder()
                .success(true)
                .output(output)
                .completedAt(LocalDateTime.now())
                .build();
    }

    public static AgentResult success(String output, Map<String, Object> metadata) {
        return AgentResult.builder()
                .success(true)
                .output(output)
                .metadata(metadata)
                .completedAt(LocalDateTime.now())
                .build();
    }

    public static AgentResult failure(String errorMessage) {
        return AgentResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .completedAt(LocalDateTime.now())
                .build();
    }
}

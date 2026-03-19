package com.aidevplatform.domain.event;

import com.aidevplatform.common.enums.PipelinePhase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineEvent {

    private Long pipelineId;
    private Long projectId;
    private Long requirementId;
    private PipelinePhase fromPhase;
    private PipelinePhase toPhase;
    private String payload;
    private LocalDateTime timestamp;

    public static PipelineEvent phaseTransition(Long pipelineId, PipelinePhase from, PipelinePhase to, String payload) {
        return PipelineEvent.builder()
                .pipelineId(pipelineId)
                .fromPhase(from)
                .toPhase(to)
                .payload(payload)
                .timestamp(LocalDateTime.now())
                .build();
    }
}

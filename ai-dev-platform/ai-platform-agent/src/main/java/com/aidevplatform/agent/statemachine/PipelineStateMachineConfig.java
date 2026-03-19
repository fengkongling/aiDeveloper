package com.aidevplatform.agent.statemachine;

import com.aidevplatform.common.enums.PipelinePhase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

import java.util.EnumSet;

/**
 * 流水线状态机配置 — 使用 Spring State Machine 管控阶段合法流转。
 * 保证流水线只能按 需求→PRD→架构→开发→CR→测试→部署 的顺序推进。
 */
@Slf4j
@Configuration
@EnableStateMachine
public class PipelineStateMachineConfig
        extends EnumStateMachineConfigurerAdapter<PipelinePhase, PipelineEvent> {

    @Override
    public void configure(StateMachineStateConfigurer<PipelinePhase, PipelineEvent> states) throws Exception {
        states.withStates()
                .initial(PipelinePhase.REQUIREMENT)
                .end(PipelinePhase.DEPLOYMENT)
                .states(EnumSet.allOf(PipelinePhase.class));
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<PipelinePhase, PipelineEvent> transitions) throws Exception {
        transitions
                .withExternal()
                    .source(PipelinePhase.REQUIREMENT).target(PipelinePhase.PRD)
                    .event(PipelineEvent.GENERATE_PRD)
                .and()
                .withExternal()
                    .source(PipelinePhase.PRD).target(PipelinePhase.ARCHITECTURE)
                    .event(PipelineEvent.DESIGN_ARCHITECTURE)
                .and()
                .withExternal()
                    .source(PipelinePhase.ARCHITECTURE).target(PipelinePhase.DEVELOPMENT)
                    .event(PipelineEvent.GENERATE_CODE)
                .and()
                .withExternal()
                    .source(PipelinePhase.DEVELOPMENT).target(PipelinePhase.CODE_REVIEW)
                    .event(PipelineEvent.REVIEW_CODE)
                .and()
                .withExternal()
                    .source(PipelinePhase.CODE_REVIEW).target(PipelinePhase.TESTING)
                    .event(PipelineEvent.RUN_TESTS)
                .and()
                .withExternal()
                    .source(PipelinePhase.TESTING).target(PipelinePhase.DEPLOYMENT)
                    .event(PipelineEvent.DEPLOY);
    }
}

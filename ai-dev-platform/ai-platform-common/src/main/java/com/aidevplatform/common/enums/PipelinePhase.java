package com.aidevplatform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PipelinePhase {

    REQUIREMENT("requirement", "需求分析", 1),
    PRD("prd", "PRD生成", 2),
    ARCHITECTURE("architecture", "技术方案设计", 3),
    DEVELOPMENT("development", "代码生成", 4),
    CODE_REVIEW("code_review", "代码审查", 5),
    TESTING("testing", "自动测试", 6),
    DEPLOYMENT("deployment", "自动部署", 7);

    private final String code;
    private final String name;
    private final int order;
}

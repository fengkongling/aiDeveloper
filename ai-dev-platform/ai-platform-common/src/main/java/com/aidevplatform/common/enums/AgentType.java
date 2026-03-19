package com.aidevplatform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AgentType {

    PRODUCT("product", "产品经理Agent", "负责需求分析与PRD生成"),
    ARCHITECT("architect", "架构师Agent", "负责技术方案设计"),
    DEVELOPER("developer", "开发Agent", "负责自动生成代码"),
    CODE_REVIEW("code_review", "CodeReviewAgent", "负责代码审查"),
    QA("qa", "QA测试Agent", "负责自动测试"),
    DEVOPS("devops", "DevOpsAgent", "负责自动部署"),
    PROJECT_MANAGER("project_manager", "项目管理Agent", "负责项目协调管理");

    private final String code;
    private final String name;
    private final String description;

    public static AgentType fromCode(String code) {
        for (AgentType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown agent type: " + code);
    }
}

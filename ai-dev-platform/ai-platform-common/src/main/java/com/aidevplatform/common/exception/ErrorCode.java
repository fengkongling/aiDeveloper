package com.aidevplatform.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(0, "成功"),
    SYSTEM_ERROR(10000, "系统异常"),
    PARAM_ERROR(10001, "参数错误"),
    NOT_FOUND(10002, "资源不存在"),

    AGENT_ERROR(20000, "Agent执行异常"),
    AGENT_TIMEOUT(20001, "Agent执行超时"),
    AGENT_PHASE_INVALID(20002, "Agent阶段无效"),

    LLM_ERROR(30000, "LLM调用异常"),
    LLM_RATE_LIMIT(30001, "LLM请求限流"),
    LLM_TOKEN_EXCEED(30002, "Token超出限制"),

    RAG_ERROR(40000, "RAG检索异常"),
    VECTOR_DB_ERROR(40001, "向量数据库异常"),

    GIT_ERROR(50000, "Git操作异常"),
    CI_CD_ERROR(50001, "CI/CD异常"),
    K8S_ERROR(50002, "Kubernetes操作异常"),

    CODE_PARSE_ERROR(60000, "代码解析异常"),
    CODE_GENERATE_ERROR(60001, "代码生成异常");

    private final int code;
    private final String message;
}

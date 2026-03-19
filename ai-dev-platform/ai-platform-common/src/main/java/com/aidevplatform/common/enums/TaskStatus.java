package com.aidevplatform.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskStatus {

    PENDING("pending", "待处理"),
    RUNNING("running", "运行中"),
    SUCCESS("success", "成功"),
    FAILED("failed", "失败"),
    CANCELLED("cancelled", "已取消"),
    WAITING_REVIEW("waiting_review", "等待审核"),
    RETRYING("retrying", "重试中");

    private final String code;
    private final String description;
}

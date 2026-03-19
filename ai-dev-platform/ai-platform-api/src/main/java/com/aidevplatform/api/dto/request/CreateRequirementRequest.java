package com.aidevplatform.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRequirementRequest {

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotBlank(message = "业务背景不能为空")
    private String businessBackground;

    @NotBlank(message = "用户类型不能为空")
    private String userType;

    @NotBlank(message = "功能描述不能为空")
    private String functionDescription;

    private String priority;
}

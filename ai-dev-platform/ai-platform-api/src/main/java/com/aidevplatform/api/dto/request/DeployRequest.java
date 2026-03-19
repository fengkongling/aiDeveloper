package com.aidevplatform.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeployRequest {

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotBlank(message = "环境不能为空")
    private String environment;

    @NotBlank(message = "分支不能为空")
    private String branch;

    private String imageTag;
}

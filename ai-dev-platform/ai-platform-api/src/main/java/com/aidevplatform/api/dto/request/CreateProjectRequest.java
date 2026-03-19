package com.aidevplatform.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateProjectRequest {

    @NotBlank(message = "项目名称不能为空")
    private String name;

    private String description;
    private String gitRepoUrl;
    private String defaultBranch;
    private String techStack;
}

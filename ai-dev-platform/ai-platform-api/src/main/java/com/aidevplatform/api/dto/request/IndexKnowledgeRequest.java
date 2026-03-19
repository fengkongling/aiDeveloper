package com.aidevplatform.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class IndexKnowledgeRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotBlank(message = "分类不能为空")
    private String category;
}

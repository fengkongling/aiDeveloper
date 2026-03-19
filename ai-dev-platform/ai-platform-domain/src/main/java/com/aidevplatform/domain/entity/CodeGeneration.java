package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_code_generation")
public class CodeGeneration extends BaseEntity {

    private Long projectId;
    private Long taskId;
    private Long techDesignId;
    private String filePath;
    private String language;
    private String generatedCode;
    private String diffPatch;
    private String branch;
    private String commitHash;
    private String pullRequestUrl;
    private String status;
}

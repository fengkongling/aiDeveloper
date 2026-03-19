package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_code_review_record")
public class CodeReviewRecord extends BaseEntity {

    private Long projectId;
    private Long codeGenerationId;
    private String reviewType;
    private String severity;
    private String filePath;
    private Integer lineNumber;
    private String issueDescription;
    private String suggestion;
    private String fixedCode;
    private Boolean autoFixed;
    private String status;
}

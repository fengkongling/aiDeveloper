package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_prd_document")
public class PrdDocument extends BaseEntity {

    private Long requirementId;
    private Long projectId;
    private String productBackground;
    private String userStories;
    private String featureList;
    private String pagePrototype;
    private String apiDesign;
    private String dataStructure;
    private String version;
    private String status;
    private String rawContent;
}

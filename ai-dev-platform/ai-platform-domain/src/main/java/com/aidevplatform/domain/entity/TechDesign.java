package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_tech_design")
public class TechDesign extends BaseEntity {

    private Long prdId;
    private Long projectId;
    private String systemArchitecture;
    private String databaseDesign;
    private String apiInterface;
    private String techSelection;
    private String sequenceDiagram;
    private String version;
    private String status;
}

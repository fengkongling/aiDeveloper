package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_requirement")
public class Requirement extends BaseEntity {

    private Long projectId;
    private String title;
    private String businessBackground;
    private String userType;
    private String functionDescription;
    private String priority;
    private String status;
}

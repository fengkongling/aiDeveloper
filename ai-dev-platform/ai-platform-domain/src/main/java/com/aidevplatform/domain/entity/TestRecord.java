package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_test_record")
public class TestRecord extends BaseEntity {

    private Long projectId;
    private Long taskId;
    private String testType;
    private String testCode;
    private String testResult;
    private Integer totalCases;
    private Integer passedCases;
    private Integer failedCases;
    private Double coverageRate;
    private String status;
}

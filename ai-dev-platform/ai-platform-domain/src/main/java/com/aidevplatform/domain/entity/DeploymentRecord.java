package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_deployment_record")
public class DeploymentRecord extends BaseEntity {

    private Long projectId;
    private Long taskId;
    private String environment;
    private String branch;
    private String commitHash;
    private String dockerImage;
    private String k8sNamespace;
    private String pipelineUrl;
    private String status;
    private LocalDateTime deployedAt;
    private String rollbackVersion;
}

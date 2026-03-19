package com.aidevplatform.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_project")
public class Project extends BaseEntity {

    private String name;
    private String description;
    private String gitRepoUrl;
    private String defaultBranch;
    private String techStack;
    private String status;
    private Long ownerId;
}

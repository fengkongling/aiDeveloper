package com.aidevplatform.devops.ci;

/**
 * CI/CD 服务接口 — 触发构建、测试、部署流水线。
 */
public interface CiCdService {

    String triggerPipeline(Long projectId, String branch);

    CiPipelineStatus getPipelineStatus(String pipelineId);

    String triggerBuild(Long projectId, String branch);

    String triggerDeploy(Long projectId, String environment, String imageTag);
}

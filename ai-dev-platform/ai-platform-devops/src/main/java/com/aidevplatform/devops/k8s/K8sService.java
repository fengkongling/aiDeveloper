package com.aidevplatform.devops.k8s;

/**
 * Kubernetes 操作服务接口。
 */
public interface K8sService {

    void deploy(String namespace, String deploymentName, String image);

    void rollback(String namespace, String deploymentName, String version);

    K8sDeploymentStatus getDeploymentStatus(String namespace, String deploymentName);

    void scaleDeployment(String namespace, String deploymentName, int replicas);
}

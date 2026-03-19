package com.aidevplatform.devops.k8s;

import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Kubernetes 服务实现 — 基于 Fabric8 Kubernetes Client。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class K8sServiceImpl implements K8sService {

    private final KubernetesClient kubernetesClient;

    @Override
    public void deploy(String namespace, String deploymentName, String image) {
        try {
            Deployment deployment = kubernetesClient.apps().deployments()
                    .inNamespace(namespace)
                    .withName(deploymentName)
                    .get();

            if (deployment != null) {
                deployment.getSpec().getTemplate().getSpec()
                        .getContainers().get(0).setImage(image);
                kubernetesClient.apps().deployments()
                        .inNamespace(namespace)
                        .resource(deployment)
                        .update();
                log.info("部署更新成功: ns={}, name={}, image={}", namespace, deploymentName, image);
            }
        } catch (Exception e) {
            log.error("K8s部署失败", e);
            throw new BizException(ErrorCode.K8S_ERROR, e);
        }
    }

    @Override
    public void rollback(String namespace, String deploymentName, String version) {
        log.info("回滚部署: ns={}, name={}, version={}", namespace, deploymentName, version);
        // TODO: 集成 K8s rollback API
    }

    @Override
    public K8sDeploymentStatus getDeploymentStatus(String namespace, String deploymentName) {
        Deployment deployment = kubernetesClient.apps().deployments()
                .inNamespace(namespace)
                .withName(deploymentName)
                .get();

        if (deployment == null) {
            return K8sDeploymentStatus.builder()
                    .namespace(namespace)
                    .deploymentName(deploymentName)
                    .status("NOT_FOUND")
                    .build();
        }

        return K8sDeploymentStatus.builder()
                .namespace(namespace)
                .deploymentName(deploymentName)
                .status("RUNNING")
                .replicas(deployment.getSpec().getReplicas())
                .readyReplicas(deployment.getStatus().getReadyReplicas() != null
                        ? deployment.getStatus().getReadyReplicas() : 0)
                .image(deployment.getSpec().getTemplate().getSpec()
                        .getContainers().get(0).getImage())
                .build();
    }

    @Override
    public void scaleDeployment(String namespace, String deploymentName, int replicas) {
        kubernetesClient.apps().deployments()
                .inNamespace(namespace)
                .withName(deploymentName)
                .scale(replicas);
        log.info("扩缩容: ns={}, name={}, replicas={}", namespace, deploymentName, replicas);
    }
}

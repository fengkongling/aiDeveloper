package com.aidevplatform.devops.k8s;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class K8sDeploymentStatus {
    private String namespace;
    private String deploymentName;
    private String status;
    private int replicas;
    private int readyReplicas;
    private String image;
}

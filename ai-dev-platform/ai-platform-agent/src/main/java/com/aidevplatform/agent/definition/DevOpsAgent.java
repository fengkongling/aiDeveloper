package com.aidevplatform.agent.definition;

import com.aidevplatform.agent.context.AgentContext;
import com.aidevplatform.agent.core.AbstractAgent;
import com.aidevplatform.agent.core.AgentResult;
import com.aidevplatform.common.enums.AgentType;
import com.aidevplatform.devops.git.GitService;
import com.aidevplatform.devops.ci.CiCdService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * DevOps Agent：自动执行 Git commit → PR → CI/CD → K8s 部署。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DevOpsAgent extends AbstractAgent {

    private final GitService gitService;
    private final CiCdService ciCdService;

    @Override
    public AgentType getType() {
        return AgentType.DEVOPS;
    }

    @Override
    protected AgentResult doExecute(AgentContext context) {
        Long projectId = context.getProjectId();
        String code = context.getGeneratedCode();

        String branch = "ai/feature-" + context.getRequirementId();
        gitService.createBranch(projectId, branch);
        String commitHash = gitService.commitCode(projectId, branch, code,
                "feat: AI generated code for requirement #" + context.getRequirementId());
        String prUrl = gitService.createPullRequest(projectId, branch,
                "AI Generated: Requirement #" + context.getRequirementId());

        String pipelineUrl = ciCdService.triggerPipeline(projectId, branch);

        context.setDeployResult(prUrl);

        return AgentResult.success(prUrl, Map.of(
                "type", "deployment",
                "branch", branch,
                "commitHash", commitHash,
                "prUrl", prUrl,
                "pipelineUrl", pipelineUrl
        ));
    }
}

package com.aidevplatform.api.controller;

import com.aidevplatform.api.dto.request.DeployRequest;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.devops.ci.CiCdService;
import com.aidevplatform.devops.ci.CiPipelineStatus;
import com.aidevplatform.domain.entity.DeploymentRecord;
import com.aidevplatform.domain.repository.DeploymentRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面7：CI/CD 页面 — build / test / deploy 状态展示，支持 dev / test / prod 环境
 */
@Tag(name = "CI/CD", description = "持续集成与持续部署")
@RestController
@RequestMapping("/api/v1/cicd")
@RequiredArgsConstructor
public class CiCdController {

    private final CiCdService ciCdService;
    private final DeploymentRepository deploymentRepository;

    @Operation(summary = "触发CI/CD流水线")
    @PostMapping("/trigger")
    public Result<String> triggerPipeline(@Valid @RequestBody DeployRequest request) {
        String pipelineUrl = ciCdService.triggerPipeline(request.getProjectId(), request.getBranch());
        return Result.ok(pipelineUrl);
    }

    @Operation(summary = "查询流水线状态")
    @GetMapping("/status/{pipelineId}")
    public Result<CiPipelineStatus> getPipelineStatus(@PathVariable String pipelineId) {
        return Result.ok(ciCdService.getPipelineStatus(pipelineId));
    }

    @Operation(summary = "触发部署")
    @PostMapping("/deploy")
    public Result<String> deploy(@Valid @RequestBody DeployRequest request) {
        String result = ciCdService.triggerDeploy(
                request.getProjectId(), request.getEnvironment(), request.getImageTag());

        DeploymentRecord record = new DeploymentRecord();
        record.setProjectId(request.getProjectId());
        record.setEnvironment(request.getEnvironment());
        record.setBranch(request.getBranch());
        record.setStatus("deploying");
        deploymentRepository.insert(record);

        return Result.ok(result);
    }

    @Operation(summary = "查询项目部署记录")
    @GetMapping("/deployments/{projectId}")
    public Result<List<DeploymentRecord>> listDeployments(@PathVariable Long projectId) {
        return Result.ok(deploymentRepository.selectList(
                new LambdaQueryWrapper<DeploymentRecord>()
                        .eq(DeploymentRecord::getProjectId, projectId)
                        .orderByDesc(DeploymentRecord::getCreatedAt)));
    }
}

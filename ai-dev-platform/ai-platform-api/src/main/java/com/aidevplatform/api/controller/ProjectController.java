package com.aidevplatform.api.controller;

import com.aidevplatform.ai.codeintel.CodeIntelligenceService;
import com.aidevplatform.api.dto.request.CreateProjectRequest;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.Project;
import com.aidevplatform.domain.repository.ProjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "项目管理", description = "项目创建与管理")
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final CodeIntelligenceService codeIntelService;

    @Operation(summary = "创建项目")
    @PostMapping
    public Result<Project> create(@Valid @RequestBody CreateProjectRequest request) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setGitRepoUrl(request.getGitRepoUrl());
        project.setDefaultBranch(request.getDefaultBranch() != null ? request.getDefaultBranch() : "main");
        project.setTechStack(request.getTechStack());
        project.setStatus("active");
        projectRepository.insert(project);
        return Result.ok(project);
    }

    @Operation(summary = "项目列表")
    @GetMapping
    public Result<List<Project>> list() {
        return Result.ok(projectRepository.selectList(null));
    }

    @Operation(summary = "索引项目代码库")
    @PostMapping("/{projectId}/index")
    public Result<String> indexRepo(@PathVariable Long projectId, @RequestParam String repoPath) {
        codeIntelService.indexRepository(projectId, repoPath);
        return Result.ok("索引完成");
    }
}

package com.aidevplatform.api.controller;

import com.aidevplatform.api.dto.request.CreateRequirementRequest;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.Requirement;
import com.aidevplatform.domain.repository.RequirementRepository;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 页面1：需求输入页面 — 业务背景 + 用户类型 + 功能描述 → 触发生成PRD
 */
@Tag(name = "需求管理", description = "需求输入与管理")
@RestController
@RequestMapping("/api/v1/requirements")
@RequiredArgsConstructor
public class RequirementController {

    private final RequirementRepository requirementRepository;

    @Operation(summary = "创建需求")
    @PostMapping
    public Result<Requirement> create(@Valid @RequestBody CreateRequirementRequest request) {
        Requirement req = new Requirement();
        req.setProjectId(request.getProjectId());
        req.setTitle(request.getFunctionDescription().substring(0,
                Math.min(request.getFunctionDescription().length(), 50)));
        req.setBusinessBackground(request.getBusinessBackground());
        req.setUserType(request.getUserType());
        req.setFunctionDescription(request.getFunctionDescription());
        req.setPriority(request.getPriority() != null ? request.getPriority() : "medium");
        req.setStatus("pending");
        requirementRepository.insert(req);
        return Result.ok(req);
    }

    @Operation(summary = "查询项目需求列表")
    @GetMapping("/project/{projectId}")
    public Result<List<Requirement>> listByProject(@PathVariable Long projectId) {
        List<Requirement> list = requirementRepository.selectList(
                new LambdaQueryWrapper<Requirement>()
                        .eq(Requirement::getProjectId, projectId)
                        .orderByDesc(Requirement::getCreatedAt));
        return Result.ok(list);
    }

    @Operation(summary = "获取需求详情")
    @GetMapping("/{id}")
    public Result<Requirement> getById(@PathVariable Long id) {
        return Result.ok(requirementRepository.selectById(id));
    }
}

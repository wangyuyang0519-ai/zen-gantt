package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zengantt.server.dto.response.Result;
import com.zengantt.server.entity.zen.Project;
import com.zengantt.server.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目管理接口
 */
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * 获取项目列表
     */
    @GetMapping
    @DS("zentao")
    public Result<List<Project>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {

        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getDeleted, "0");

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Project::getType, type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Project::getStatus, status);
        }

        wrapper.orderByDesc(Project::getId);
        List<Project> list = projectService.list(wrapper);
        return Result.success(list);
    }

    /**
     * 获取项目详情
     */
    @GetMapping("/{id}")
    @DS("zentao")
    public Result<Project> detail(@PathVariable Integer id) {
        Project project = projectService.getById(id);
        return Result.success(project);
    }
}

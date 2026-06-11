package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zengantt.server.dto.request.TaskQueryRequest;
import com.zengantt.server.dto.response.Result;
import com.zengantt.server.dto.response.TaskDTO;
import com.zengantt.server.entity.zen.Story;
import com.zengantt.server.entity.zen.Task;
import com.zengantt.server.service.StoryService;
import com.zengantt.server.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务管理接口
 */
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final StoryService storyService;

    /**
     * 获取任务列表
     */
    @GetMapping
    @DS("zentao")
    public Result<Page<TaskDTO>> list(TaskQueryRequest request) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getDeleted, "0");

        if (request.getProjectId() != null) {
            wrapper.eq(Task::getProject, request.getProjectId());
        }
        if (request.getStoryId() != null) {
            wrapper.eq(Task::getStory, request.getStoryId());
        }
        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            wrapper.eq(Task::getStatus, request.getStatus());
        }
        if (request.getType() != null && !request.getType().isEmpty()) {
            wrapper.eq(Task::getType, request.getType());
        }
        if (request.getPri() != null) {
            wrapper.eq(Task::getPri, request.getPri());
        }
        if (request.getAssignedTo() != null && !request.getAssignedTo().isEmpty()) {
            wrapper.eq(Task::getAssignedTo, request.getAssignedTo());
        }
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            wrapper.like(Task::getName, request.getKeyword());
        }

        wrapper.orderByDesc(Task::getId);
        Page<Task> pageResult = taskService.page(new Page<>(request.getPage(), request.getSize()), wrapper);

        // 查询关联需求
        List<Integer> storyIds = pageResult.getRecords().stream()
                .map(Task::getStory)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, Story> storyMap = storyIds.isEmpty() ? Collections.emptyMap() :
                storyService.listByIds(storyIds)
                        .stream()
                        .collect(Collectors.toMap(Story::getId, s -> s));

        // 转换为 DTO
        List<TaskDTO> dtoList = pageResult.getRecords().stream().map(task -> {
            TaskDTO dto = new TaskDTO();
            BeanUtils.copyProperties(task, dto);
            Story story = storyMap.get(task.getStory());
            if (story != null) {
                TaskDTO.StoryInfo si = new TaskDTO.StoryInfo();
                si.setId(story.getId());
                si.setTitle(story.getTitle());
                dto.setStory(si);
            }
            return dto;
        }).collect(Collectors.toList());

        Page<TaskDTO> result = new Page<>();
        result.setRecords(dtoList);
        result.setTotal(pageResult.getTotal());
        result.setSize(pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setPages(pageResult.getPages());

        return Result.success(result);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{id}")
    @DS("zentao")
    public Result<Task> detail(@PathVariable Integer id) {
        Task task = taskService.getById(id);
        return Result.success(task);
    }

    /**
     * 获取任务看板数据（按状态分组）
     */
    @GetMapping("/board")
    @DS("zentao")
    public Result<Map<String, List<TaskDTO>>> board(@RequestParam(required = false) Integer projectId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getDeleted, "0");
        if (projectId != null) {
            wrapper.eq(Task::getProject, projectId);
        }
        wrapper.orderByDesc(Task::getPri);
        List<Task> tasks = taskService.list(wrapper);

        // 查询关联需求
        List<Integer> storyIds = tasks.stream()
                .map(Task::getStory)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, Story> storyMap = storyIds.isEmpty() ? Collections.emptyMap() :
                storyService.listByIds(storyIds)
                        .stream()
                        .collect(Collectors.toMap(Story::getId, s -> s));

        // 转换为 DTO
        List<TaskDTO> dtoList = tasks.stream().map(task -> {
            TaskDTO dto = new TaskDTO();
            BeanUtils.copyProperties(task, dto);
            Story story = storyMap.get(task.getStory());
            if (story != null) {
                TaskDTO.StoryInfo si = new TaskDTO.StoryInfo();
                si.setId(story.getId());
                si.setTitle(story.getTitle());
                dto.setStory(si);
            }
            return dto;
        }).collect(Collectors.toList());

        // 按状态分组
        Map<String, List<TaskDTO>> boardData = new LinkedHashMap<>();
        boardData.put("wait", dtoList.stream().filter(t -> "wait".equals(t.getStatus())).collect(Collectors.toList()));
        boardData.put("doing", dtoList.stream().filter(t -> "doing".equals(t.getStatus())).collect(Collectors.toList()));
        boardData.put("done", dtoList.stream().filter(t -> "done".equals(t.getStatus())).collect(Collectors.toList()));
        boardData.put("pause", dtoList.stream().filter(t -> "pause".equals(t.getStatus())).collect(Collectors.toList()));
        boardData.put("cancel", dtoList.stream().filter(t -> "cancel".equals(t.getStatus())).collect(Collectors.toList()));
        boardData.put("closed", dtoList.stream().filter(t -> "closed".equals(t.getStatus())).collect(Collectors.toList()));

        return Result.success(boardData);
    }
}

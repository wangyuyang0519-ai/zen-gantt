package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.zengantt.server.dto.response.GanttDataDTO;
import com.zengantt.server.dto.response.Result;
import com.zengantt.server.service.GanttService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 甘特图接口
 */
@RestController
@RequestMapping("/api/v1/gantt")
@RequiredArgsConstructor
public class GanttController {

    private final GanttService ganttService;

    /**
     * 获取项目甘特图数据
     */
    @GetMapping("/projects/{projectId}")
    @DS("zentao")
    public Result<GanttDataDTO> getProjectGantt(
            @PathVariable Integer projectId,
            @RequestParam(required = false) List<String> storyAssignee,
            @RequestParam(required = false) List<String> taskAssignee) {
        GanttDataDTO data = ganttService.buildGanttData(projectId, storyAssignee, taskAssignee);
        return Result.success(data);
    }
}

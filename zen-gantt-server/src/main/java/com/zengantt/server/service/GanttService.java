package com.zengantt.server.service;

import com.zengantt.server.dto.response.GanttDataDTO;

import java.util.List;

/**
 * 甘特图服务接口
 */
public interface GanttService {

    /**
     * 获取项目甘特图数据
     */
    GanttDataDTO buildGanttData(Integer projectId, List<String> storyAssigneeList, List<String> taskAssigneeList);
}

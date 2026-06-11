package com.zengantt.server.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zengantt.server.dto.response.GanttDataDTO;
import com.zengantt.server.dto.response.GanttNodeDTO;
import com.zengantt.server.entity.zen.*;
import com.zengantt.server.mapper.zen.*;
import com.zengantt.server.service.GanttService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 甘特图服务实现
 */
@Service
@DS("zentao")
@RequiredArgsConstructor
public class GanttServiceImpl implements GanttService {

    private final ProjectMapper projectMapper;
    private final StoryMapper storyMapper;
    private final TaskMapper taskMapper;
    private final ProjectStoryMapper projectStoryMapper;

    @Override
    public GanttDataDTO buildGanttData(Integer projectId, List<String> storyAssigneeList, List<String> taskAssigneeList) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            return new GanttDataDTO();
        }

        GanttDataDTO result = new GanttDataDTO();
        GanttDataDTO.ProjectInfo pi = new GanttDataDTO.ProjectInfo();
        pi.setId(project.getId());
        pi.setName(project.getName());
        pi.setBegin(project.getBegin());
        pi.setEnd(project.getEnd());
        result.setProject(pi);

        LambdaQueryWrapper<ProjectStory> psWrapper = new LambdaQueryWrapper<>();
        psWrapper.eq(ProjectStory::getProject, projectId);
        List<ProjectStory> projectStories = projectStoryMapper.selectList(psWrapper);

        List<Integer> storyIds = projectStories.stream()
                .map(ProjectStory::getStory)
                .distinct()
                .collect(Collectors.toList());

        if (storyIds.isEmpty()) {
            result.setNodes(new ArrayList<>());
            result.setTimeRange(new GanttDataDTO.TimeRange());
            return result;
        }

        // 查询需求（带需求负责人筛选）
        LambdaQueryWrapper<Story> storyWrapper = new LambdaQueryWrapper<>();
        storyWrapper.in(Story::getId, storyIds);
        storyWrapper.eq(Story::getDeleted, "0");
        if (storyAssigneeList != null && !storyAssigneeList.isEmpty()) {
            storyWrapper.in(Story::getAssignedTo, storyAssigneeList);
        }
        List<Story> stories = storyMapper.selectList(storyWrapper);
        stories.sort(Comparator.comparing(Story::getId).reversed());

        // 如果需求负责人筛选后有结果，再过滤 storyIds
        List<Integer> filteredStoryIds = stories.stream().map(Story::getId).collect(Collectors.toList());

        // 查询任务（带任务负责人筛选）
        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(Task::getProject, projectId);
        taskWrapper.eq(Task::getDeleted, "0");
        taskWrapper.in(Task::getStory, filteredStoryIds);
        if (taskAssigneeList != null && !taskAssigneeList.isEmpty()) {
            taskWrapper.in(Task::getAssignedTo, taskAssigneeList);
        }
        List<Task> tasks = taskMapper.selectList(taskWrapper);

        Map<Integer, List<Task>> taskByStory = tasks.stream()
                .filter(t -> t.getStory() != null && t.getStory() > 0)
                .collect(Collectors.groupingBy(Task::getStory));

        List<GanttNodeDTO> nodes = new ArrayList<>();
        String minDate = null;
        String maxDate = null;

        for (Story story : stories) {
            List<Task> storyTasks = taskByStory.getOrDefault(story.getId(), Collections.emptyList());

            // 如果任务负责人筛选后有结果，但没有任务关联到这个需求，跳过
            if (taskAssigneeList != null && !taskAssigneeList.isEmpty() && storyTasks.isEmpty()) {
                continue;
            }

            GanttNodeDTO storyNode = new GanttNodeDTO();
            storyNode.setId("story_" + story.getId());
            storyNode.setType("story");
            storyNode.setName(story.getTitle());
            storyNode.setStatus(story.getStatus());
            storyNode.setAssignedTo(story.getAssignedTo());
            storyNode.setOpen(true);

            List<GanttNodeDTO> taskNodes = new ArrayList<>();
            String storyMinDate = null;
            String storyMaxDate = null;
            BigDecimal storyEstimate = BigDecimal.ZERO;
            BigDecimal storyConsumed = BigDecimal.ZERO;
            BigDecimal storyLeft = BigDecimal.ZERO;

            for (int i = 0; i < storyTasks.size(); i++) {
                Task task = storyTasks.get(i);
                GanttNodeDTO taskNode = buildTaskNode(task, i);
                taskNodes.add(taskNode);

                if (taskNode.getStart() != null) {
                    if (storyMinDate == null || taskNode.getStart().compareTo(storyMinDate) < 0) {
                        storyMinDate = taskNode.getStart();
                    }
                }
                if (taskNode.getEnd() != null) {
                    if (storyMaxDate == null || taskNode.getEnd().compareTo(storyMaxDate) > 0) {
                        storyMaxDate = taskNode.getEnd();
                    }
                }

                storyEstimate = storyEstimate.add(task.getEstimate() != null ? task.getEstimate() : BigDecimal.ZERO);
                storyConsumed = storyConsumed.add(task.getConsumed() != null ? task.getConsumed() : BigDecimal.ZERO);
                storyLeft = storyLeft.add(task.getLeft() != null ? task.getLeft() : BigDecimal.ZERO);

                if (i > 0) {
                    taskNode.setDependencies(Collections.singletonList("task_" + storyTasks.get(i - 1).getId()));
                }
            }

            storyNode.setChildren(taskNodes);
            storyNode.setEstimate(storyEstimate);
            storyNode.setConsumed(storyConsumed);
            storyNode.setLeft(storyLeft);

            if (storyMinDate != null && storyMaxDate != null) {
                storyNode.setStart(storyMinDate);
                storyNode.setEnd(storyMaxDate);
            } else {
                storyNode.setStart(DateUtil.today());
                storyNode.setEnd(DateUtil.today());
            }

            storyNode.setProgress(calculateProgress(storyConsumed, storyLeft));
            nodes.add(storyNode);

            if (storyNode.getStart() != null) {
                if (minDate == null || storyNode.getStart().compareTo(minDate) < 0) {
                    minDate = storyNode.getStart();
                }
            }
            if (storyNode.getEnd() != null) {
                if (maxDate == null || storyNode.getEnd().compareTo(maxDate) > 0) {
                    maxDate = storyNode.getEnd();
                }
            }
        }

        result.setNodes(nodes);

        GanttDataDTO.TimeRange timeRange = new GanttDataDTO.TimeRange();
        timeRange.setStart(minDate != null ? minDate : DateUtil.today());
        timeRange.setEnd(maxDate != null ? maxDate : DateUtil.today());
        result.setTimeRange(timeRange);

        return result;
    }

    private GanttNodeDTO buildTaskNode(Task task, int index) {
        GanttNodeDTO node = new GanttNodeDTO();
        node.setId("task_" + task.getId());
        node.setType("task");
        node.setName(task.getName());
        node.setStatus(task.getStatus());
        node.setAssignedTo(task.getAssignedTo());
        node.setEstimate(task.getEstimate());
        node.setConsumed(task.getConsumed());
        node.setLeft(task.getLeft());
        node.setTaskType(task.getType());
        node.setProgress(calculateProgress(task.getConsumed(), task.getLeft()));

        String start = calculateStartDate(task);
        String end = calculateEndDate(task, start);
        node.setStart(start);
        node.setEnd(end);

        return node;
    }

    private String calculateStartDate(Task task) {
        if (task.getEstStarted() != null && !task.getEstStarted().isEmpty()
                && !"0000-00-00".equals(task.getEstStarted())) {
            return task.getEstStarted();
        }
        if (task.getRealStarted() != null && !task.getRealStarted().isEmpty()
                && !"0000-00-00 00:00:00".equals(task.getRealStarted())) {
            return task.getRealStarted().substring(0, 10);
        }
        if (task.getOpenedDate() != null && !task.getOpenedDate().isEmpty()
                && !"0000-00-00 00:00:00".equals(task.getOpenedDate())) {
            return task.getOpenedDate().substring(0, 10);
        }
        return DateUtil.today();
    }

    private String calculateEndDate(Task task, String startDate) {
        if (task.getDeadline() != null && !task.getDeadline().isEmpty()
                && !"0000-00-00".equals(task.getDeadline())) {
            return task.getDeadline();
        }
        if (task.getEstimate() != null && task.getEstimate().compareTo(BigDecimal.ZERO) > 0) {
            int days = (int) Math.ceil(task.getEstimate().doubleValue() / 8.0);
            if (days < 1) days = 1;
            return DateUtil.formatDate(DateUtil.offsetDay(DateUtil.parseDate(startDate), days));
        }
        return DateUtil.formatDate(DateUtil.offsetDay(DateUtil.parseDate(startDate), 1));
    }

    private Integer calculateProgress(BigDecimal consumed, BigDecimal left) {
        if (consumed == null) consumed = BigDecimal.ZERO;
        if (left == null) left = BigDecimal.ZERO;
        BigDecimal total = consumed.add(left);
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return consumed.multiply(new BigDecimal(100)).divide(total, 0, RoundingMode.HALF_UP).intValue();
    }
}

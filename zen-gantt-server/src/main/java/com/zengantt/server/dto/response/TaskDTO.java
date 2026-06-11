package com.zengantt.server.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务列表 DTO
 */
@Data
public class TaskDTO {

    private Integer id;
    private String name;
    private String type;
    private String status;
    private Integer pri;
    private BigDecimal estimate;
    private BigDecimal consumed;
    private BigDecimal left;
    private LocalDate deadline;
    private LocalDate estStarted;
    private String assignedTo;
    private LocalDateTime openedDate;
    private LocalDateTime finishedDate;

    // 关联信息
    private StoryInfo story;
    private ProjectInfo project;

    @Data
    public static class StoryInfo {
        private Integer id;
        private String title;
    }

    @Data
    public static class ProjectInfo {
        private Integer id;
        private String name;
    }
}

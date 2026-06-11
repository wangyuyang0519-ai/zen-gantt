package com.zengantt.server.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 甘特图节点 DTO
 */
@Data
public class GanttNodeDTO {

    private String id;
    private String type;              // project, story, task
    private String name;
    private String start;             // yyyy-MM-dd
    private String end;               // yyyy-MM-dd
    private Integer progress;         // 0-100
    private String status;
    private String assignedTo;
    private BigDecimal estimate;
    private BigDecimal consumed;
    private BigDecimal left;
    private String taskType;          // 禅道任务类型: develui/devel/test/...
    private List<GanttNodeDTO> children;
    private List<String> dependencies;
    private Boolean open;             // 是否展开
}

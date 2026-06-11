package com.zengantt.server.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求列表 DTO
 */
@Data
public class StoryDTO {

    private Integer id;
    private String title;
    private String type;
    private String status;
    private String stage;
    private Integer pri;
    private BigDecimal estimate;
    private String openedBy;
    private LocalDateTime openedDate;
    private String assignedTo;
    private LocalDateTime assignedDate;

    // 关联信息
    private ProductInfo product;
    private ProjectInfo project;
    private String moduleName;

    // 统计
    private Integer taskCount;
    private Integer taskCompletedCount;
    private Integer progress;

    @Data
    public static class ProductInfo {
        private Integer id;
        private String name;
    }

    @Data
    public static class ProjectInfo {
        private Integer id;
        private String name;
    }
}

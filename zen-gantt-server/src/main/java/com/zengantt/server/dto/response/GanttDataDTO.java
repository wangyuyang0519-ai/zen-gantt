package com.zengantt.server.dto.response;

import lombok.Data;

import java.util.List;

/**
 * 甘特图数据 DTO
 */
@Data
public class GanttDataDTO {

    private ProjectInfo project;
    private TimeRange timeRange;
    private List<GanttNodeDTO> nodes;

    @Data
    public static class ProjectInfo {
        private Integer id;
        private String name;
        private String begin;
        private String end;
    }

    @Data
    public static class TimeRange {
        private String start;
        private String end;
    }
}

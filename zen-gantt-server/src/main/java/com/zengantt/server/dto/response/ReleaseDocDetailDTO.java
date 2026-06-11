package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 发布文档详情 DTO
 */
@Data
public class ReleaseDocDetailDTO {

    private Long id;
    private String docNo;
    private String title;
    private String version;
    private Integer zentaoProjectId;
    private Integer zentaoExecutionId;
    private Integer zentaoProductId;
    private String publishType;
    private String publishStatus;
    private LocalDate planPublishDate;
    private LocalDate actualPublishDate;
    private String publisher;
    private String creator;
    private String contentJson;
    private String storyIds;
    private String taskIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<ReleaseDocSectionDTO> sections;
    private List<ReleaseFactoryDTO> factories;
    private List<ReleaseCodeMergeDTO> merges;
    private List<ReleaseDbScriptDTO> dbScripts;
    private List<ReleaseMiddlewareConfigDTO> middlewareConfigs;
}

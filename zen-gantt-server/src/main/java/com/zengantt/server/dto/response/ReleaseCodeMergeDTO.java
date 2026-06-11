package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 代码合并进度 DTO
 */
@Data
public class ReleaseCodeMergeDTO {

    private Long id;
    private String mergeType;
    private String appName;
    private String mergeOwner;
    private String mergeStatus;
    private String apiPackStatus;
    private String gitBranch;
    private String gitCommit;
    private String remark;
    private Integer sortOrder;
}

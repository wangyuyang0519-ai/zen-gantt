package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布文档章节 DTO
 */
@Data
public class ReleaseDocSectionDTO {

    private Long id;
    private String sectionNo;
    private String sectionTitle;
    private String parentSectionNo;
    private Integer isStandard;
    private Integer isCustom;
    private String owner;
    private String contentType;
    private String contentJson;
    private String scriptContent;
    private String scriptType;
    private String remark;
    private String execStatus;
    private String execResult;
    private LocalDateTime execTime;
    private Integer sortOrder;
}

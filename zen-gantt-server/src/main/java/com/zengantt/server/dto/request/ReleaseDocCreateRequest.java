package com.zengantt.server.dto.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 发布文档创建请求
 */
@Data
public class ReleaseDocCreateRequest {

    private String title;
    private String version;
    private Integer zentaoProjectId;
    private Integer zentaoExecutionId;
    private Integer zentaoProductId;
    private String publishType;
    private LocalDate planPublishDate;
    private String publisher;
    private Long templateId;
}

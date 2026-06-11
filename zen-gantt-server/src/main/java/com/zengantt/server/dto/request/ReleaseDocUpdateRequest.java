package com.zengantt.server.dto.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 发布文档更新请求
 */
@Data
public class ReleaseDocUpdateRequest {

    private String title;
    private String version;
    private LocalDate planPublishDate;
    private String publisher;
    private String contentJson;
    private String storyIds;
    private String taskIds;
}

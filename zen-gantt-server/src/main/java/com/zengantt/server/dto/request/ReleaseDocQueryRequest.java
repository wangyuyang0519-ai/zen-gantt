package com.zengantt.server.dto.request;

import lombok.Data;

/**
 * 发布文档查询请求
 */
@Data
public class ReleaseDocQueryRequest extends PageRequest {

    private String version;
    private String publishStatus;
    private Integer zentaoProjectId;
    private String keyword;
}

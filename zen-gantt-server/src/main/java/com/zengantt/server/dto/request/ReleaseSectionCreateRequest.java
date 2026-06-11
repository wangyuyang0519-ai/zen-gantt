package com.zengantt.server.dto.request;

import lombok.Data;

/**
 * 自定义章节创建请求
 */
@Data
public class ReleaseSectionCreateRequest {

    private String sectionTitle;
    private String parentSectionNo;
    private String owner;
    private String contentType;
    private String contentJson;
    private String scriptContent;
    private String scriptType;
    private String remark;
}

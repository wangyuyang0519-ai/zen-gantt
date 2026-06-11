package com.zengantt.server.dto.request;

import lombok.Data;

/**
 * 数据库脚本创建/更新请求
 */
@Data
public class ReleaseDbScriptRequest {

    private String scriptType;
    private String dbName;
    private String dbEnv;
    private String scriptContent;
    private Integer sortOrder;
}

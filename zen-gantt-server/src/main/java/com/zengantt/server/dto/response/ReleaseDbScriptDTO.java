package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据库脚本 DTO
 */
@Data
public class ReleaseDbScriptDTO {

    private Long id;
    private String scriptType;
    private String dbName;
    private String dbEnv;
    private String scriptContent;
    private String validateStatus;
    private String validateMessage;
    private LocalDateTime validatedAt;
    private String execStatus;
    private String execResult;
    private LocalDateTime execTime;
    private Integer sortOrder;
}

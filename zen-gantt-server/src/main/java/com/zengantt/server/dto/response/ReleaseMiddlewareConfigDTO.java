package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 中间件配置 DTO
 */
@Data
public class ReleaseMiddlewareConfigDTO {

    private Long id;
    private String configType;
    private String configSubtype;
    private String configName;
    private String configValue;
    private String targetFactory;
    private String execStatus;
    private Integer sortOrder;
}

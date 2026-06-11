package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布工厂 DTO
 */
@Data
public class ReleaseFactoryDTO {

    private Long id;
    private String factoryName;
    private String currentVersion;
    private String publishStatus;
    private LocalDateTime planPublishTime;
    private LocalDateTime actualPublishTime;
    private String remark;
    private Integer sortOrder;
}

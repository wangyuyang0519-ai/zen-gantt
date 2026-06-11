package com.zengantt.server.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发布文档列表项 DTO
 */
@Data
public class ReleaseDocListDTO {

    private Long id;
    private String docNo;
    private String title;
    private String version;
    private String publishStatus;
    private LocalDate planPublishDate;
    private LocalDate actualPublishDate;
    private String publisher;
    private String creator;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

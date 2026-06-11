package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发布文档主表 t_release_doc
 */
@Data
@TableName("t_release_doc")
public class ReleaseDoc {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String docNo;
    private String title;
    private String version;

    private Integer zentaoProjectId;
    private Integer zentaoExecutionId;
    private Integer zentaoProductId;

    private String publishType;
    private LocalDate planPublishDate;
    private LocalDate actualPublishDate;
    private String publishStatus;

    private String creator;
    private String publisher;

    private String contentJson;
    private String storyIds;
    private String taskIds;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

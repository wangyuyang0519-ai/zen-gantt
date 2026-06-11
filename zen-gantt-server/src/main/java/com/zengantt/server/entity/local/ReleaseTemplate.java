package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布文档模板 t_release_template
 */
@Data
@TableName("t_release_template")
public class ReleaseTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String templateName;
    private String templateVersion;
    private String sectionsJson;

    private Integer isDefault;
    private Integer isSystem;

    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

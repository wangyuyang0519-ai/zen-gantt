package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布工厂列表 t_release_factory
 */
@Data
@TableName("t_release_factory")
public class ReleaseFactory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long docId;

    private String factoryName;
    private String currentVersion;
    private String publishStatus;
    private LocalDateTime planPublishTime;
    private LocalDateTime actualPublishTime;
    private String remark;

    private Integer sortOrder;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

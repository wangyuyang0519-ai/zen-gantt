package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 甘特图配置表 t_gantt_config
 */
@Data
@TableName("t_gantt_config")
public class GanttConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;
    private Integer projectId;
    private String configName;
    private String configJson;
    private Integer isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

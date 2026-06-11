package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 中间件配置项 t_release_middleware_config
 */
@Data
@TableName("t_release_middleware_config")
public class ReleaseMiddlewareConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long docId;

    private String configType;
    private String configSubtype;
    private String configName;
    private String configValue;
    private String targetFactory;
    private String execStatus;

    private Integer sortOrder;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

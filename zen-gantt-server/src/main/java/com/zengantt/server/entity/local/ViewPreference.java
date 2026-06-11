package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视图偏好表 t_view_preference
 */
@Data
@TableName("t_view_preference")
public class ViewPreference {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;
    private String viewType;
    private String preferenceJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据库升级脚本 t_release_db_script
 */
@Data
@TableName("t_release_db_script")
public class ReleaseDbScript {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long docId;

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

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

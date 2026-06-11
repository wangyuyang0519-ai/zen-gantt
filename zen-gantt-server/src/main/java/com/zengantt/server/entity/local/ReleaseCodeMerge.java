package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 代码合并进度 t_release_code_merge
 */
@Data
@TableName("t_release_code_merge")
public class ReleaseCodeMerge {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long docId;

    private String mergeType;
    private String appName;
    private String mergeOwner;
    private String mergeStatus;
    private String apiPackStatus;
    private String gitBranch;
    private String gitCommit;
    private String remark;

    private Integer sortOrder;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package com.zengantt.server.entity.local;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布文档章节表 t_release_doc_section
 */
@Data
@TableName("t_release_doc_section")
public class ReleaseDocSection {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long docId;

    private String sectionNo;
    private String sectionTitle;
    private String parentSectionNo;

    private Integer isStandard;
    private Integer isCustom;

    private String owner;

    private String contentType;
    private String contentJson;

    private String scriptContent;
    private String scriptType;
    private String remark;
    private String execStatus;
    private String execResult;
    private LocalDateTime execTime;

    private Integer sortOrder;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

package com.zengantt.server.entity.zen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;


/**
 * 禅道需求表 zt_story
 */
@Data
@TableName("zt_story")
public class Story {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer product;
    private Integer branch;
    private Integer module;
    private String plan;
    private String source;
    private String sourceNote;
    private Integer fromBug;
    private String title;
    private String keywords;
    private String type;
    private String category;
    private Integer pri;
    private BigDecimal estimate;
    private String status;
    private String stage;
    private String mailto;
    private String openedBy;
    private String openedDate;
    private String assignedTo;
    private String assignedDate;
    private String lastEditedBy;
    private String lastEditedDate;
    private String reviewedBy;
    private String reviewedDate;
    private String closedBy;
    private String closedDate;
    private String closedReason;
    private Integer toBug;
    private String childStories;
    private String linkStories;
    private String linkRequirements;
    private Integer duplicateStory;
    private Integer version;
    private String deleted;
}

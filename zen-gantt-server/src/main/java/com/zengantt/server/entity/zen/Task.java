package com.zengantt.server.entity.zen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;


/**
 * 禅道任务表 zt_task
 */
@Data
@TableName("zt_task")
public class Task {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer project;
    private Integer execution;
    private Integer module;
    private Integer story;
    private Integer storyVersion;
    private Integer design;
    private Integer fromBug;
    private Integer fromIssue;
    private String name;
    private String type;
    private String mode;
    private Integer pri;
    private BigDecimal estimate;
    private BigDecimal consumed;
    private BigDecimal left;
    private String deadline;
    private String status;
    private String subStatus;
    private String color;
    private String mailto;
    @TableField("`desc`")
    private String desc;
    private String openedBy;
    private String openedDate;
    private String assignedTo;
    private String assignedDate;
    private String estStarted;
    private String realStarted;
    private String finishedBy;
    private String finishedDate;
    private String finishedList;
    private String canceledBy;
    private String canceledDate;
    private String closedBy;
    private String closedDate;
    private String closedReason;
    private String lastEditedBy;
    private String lastEditedDate;
    private String activatedDate;
    @TableField("`order`")
    private Integer order;
    private String vision;
    private String deleted;
}

package com.zengantt.server.entity.zen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 禅道项目/迭代表 zt_project
 */
@Data
@TableName("zt_project")
public class Project {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer project;
    private String model;
    private String type;
    private Integer parent;
    private Integer grade;
    private String name;
    private String code;
    private String begin;
    private String end;
    private String realBegan;
    private String realEnd;
    private Integer days;
    private String status;
    private String subStatus;
    private Integer pri;
    @TableField("`desc`")
    private String desc;
    private String openedBy;
    private String openedDate;
    private String closedBy;
    private String closedDate;
    private String canceledBy;
    private String canceledDate;
    private String po;
    private String pm;
    private String qd;
    private String rd;
    private String acl;
    private String whitelist;
    @TableField("`order`")
    private Integer order;
    private String vision;
    private String deleted;
}

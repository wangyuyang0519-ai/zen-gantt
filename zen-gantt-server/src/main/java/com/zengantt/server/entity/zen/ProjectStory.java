package com.zengantt.server.entity.zen;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 禅道项目-需求关联表 zt_projectstory
 */
@Data
@TableName("zt_projectstory")
public class ProjectStory {

    private Integer project;
    private Integer product;
    private Integer story;
    private Integer version;
    @TableField("`order`")
    private Integer order;
}

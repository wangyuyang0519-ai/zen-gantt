package com.zengantt.server.entity.zen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;



/**
 * 禅道产品表 zt_product
 */
@Data
@TableName("zt_product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;
    private String code;
    private String status;
    @TableField("`desc`")
    private String desc;
    private String po;
    private String qd;
    private String rd;
    private String acl;
    private String whitelist;
    private String createdBy;
    private String createdDate;
    private String deleted;
}

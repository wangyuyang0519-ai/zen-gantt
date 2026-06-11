package com.zengantt.server.entity.zen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 禅道用户表 zt_user
 */
@Data
@TableName("zt_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer dept;
    private String account;
    private String password;
    private String role;
    private String realname;
    private String nickname;
    private String commiter;
    private String email;
    private String gender;
    private String deleted;
}

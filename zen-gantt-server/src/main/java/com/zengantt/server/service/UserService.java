package com.zengantt.server.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zengantt.server.entity.zen.User;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    List<User> list(Wrapper<User> queryWrapper);
}

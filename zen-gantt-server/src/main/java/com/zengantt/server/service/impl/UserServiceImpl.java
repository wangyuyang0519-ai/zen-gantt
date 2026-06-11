package com.zengantt.server.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.zen.User;
import com.zengantt.server.mapper.zen.UserMapper;
import com.zengantt.server.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务实现（禅道数据源）
 */
@Service
@DS("zentao")
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public List<User> list(Wrapper<User> queryWrapper) {
        return getBaseMapper().selectList(queryWrapper);
    }
}

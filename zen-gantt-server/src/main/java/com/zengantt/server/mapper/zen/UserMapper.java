package com.zengantt.server.mapper.zen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.zen.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper（禅道数据源）
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}

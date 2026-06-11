package com.zengantt.server.mapper.zen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.zen.Story;
import org.apache.ibatis.annotations.Mapper;

/**
 * 需求 Mapper（禅道数据源）
 */
@Mapper
public interface StoryMapper extends BaseMapper<Story> {
}

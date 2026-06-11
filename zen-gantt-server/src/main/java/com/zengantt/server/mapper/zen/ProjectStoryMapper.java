package com.zengantt.server.mapper.zen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.zen.ProjectStory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目-需求关联 Mapper（禅道数据源）
 */
@Mapper
public interface ProjectStoryMapper extends BaseMapper<ProjectStory> {
}

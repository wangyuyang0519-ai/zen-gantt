package com.zengantt.server.mapper.zen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.zen.Project;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目 Mapper（禅道数据源）
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {
}

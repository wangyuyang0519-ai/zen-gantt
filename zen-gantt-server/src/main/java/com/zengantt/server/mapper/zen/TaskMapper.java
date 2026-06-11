package com.zengantt.server.mapper.zen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.zen.Task;
import org.apache.ibatis.annotations.Mapper;

/**
 * 任务 Mapper（禅道数据源）
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {
}

package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.GanttConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 甘特图配置 Mapper（本地数据源）
 */
@Mapper
public interface GanttConfigMapper extends BaseMapper<GanttConfig> {
}

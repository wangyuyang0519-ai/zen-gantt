package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ReleaseMiddlewareConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 中间件配置项 Mapper（本地数据源）
 */
@Mapper
public interface ReleaseMiddlewareConfigMapper extends BaseMapper<ReleaseMiddlewareConfig> {
}

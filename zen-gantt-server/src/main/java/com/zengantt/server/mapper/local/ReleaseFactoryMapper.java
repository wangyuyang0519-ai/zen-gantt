package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ReleaseFactory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布工厂列表 Mapper（本地数据源）
 */
@Mapper
public interface ReleaseFactoryMapper extends BaseMapper<ReleaseFactory> {
}

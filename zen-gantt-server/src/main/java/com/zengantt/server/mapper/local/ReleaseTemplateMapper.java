package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ReleaseTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布文档模板 Mapper（本地数据源）
 */
@Mapper
public interface ReleaseTemplateMapper extends BaseMapper<ReleaseTemplate> {
}

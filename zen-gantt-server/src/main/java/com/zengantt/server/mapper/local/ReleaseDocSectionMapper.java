package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ReleaseDocSection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布文档章节表 Mapper（本地数据源）
 */
@Mapper
public interface ReleaseDocSectionMapper extends BaseMapper<ReleaseDocSection> {
}

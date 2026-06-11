package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ReleaseCodeMerge;
import org.apache.ibatis.annotations.Mapper;

/**
 * 代码合并进度 Mapper（本地数据源）
 */
@Mapper
public interface ReleaseCodeMergeMapper extends BaseMapper<ReleaseCodeMerge> {
}

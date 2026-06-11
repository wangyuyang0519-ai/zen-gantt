package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ReleaseDbScript;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据库升级脚本 Mapper（本地数据源）
 */
@Mapper
public interface ReleaseDbScriptMapper extends BaseMapper<ReleaseDbScript> {
}

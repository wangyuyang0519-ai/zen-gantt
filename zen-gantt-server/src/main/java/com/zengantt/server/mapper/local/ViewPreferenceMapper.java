package com.zengantt.server.mapper.local;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.local.ViewPreference;
import org.apache.ibatis.annotations.Mapper;

/**
 * 视图偏好 Mapper（本地数据源）
 */
@Mapper
public interface ViewPreferenceMapper extends BaseMapper<ViewPreference> {
}

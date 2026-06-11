package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseMiddlewareConfig;
import com.zengantt.server.mapper.local.ReleaseMiddlewareConfigMapper;
import com.zengantt.server.service.ReleaseMiddlewareConfigService;
import org.springframework.stereotype.Service;

/**
 * 中间件配置服务实现（本地数据源）
 */
@Service
public class ReleaseMiddlewareConfigServiceImpl extends ServiceImpl<ReleaseMiddlewareConfigMapper, ReleaseMiddlewareConfig> implements ReleaseMiddlewareConfigService {
}

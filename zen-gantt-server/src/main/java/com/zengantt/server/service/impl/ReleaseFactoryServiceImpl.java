package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseFactory;
import com.zengantt.server.mapper.local.ReleaseFactoryMapper;
import com.zengantt.server.service.ReleaseFactoryService;
import org.springframework.stereotype.Service;

/**
 * 发布工厂服务实现（本地数据源）
 */
@Service
public class ReleaseFactoryServiceImpl extends ServiceImpl<ReleaseFactoryMapper, ReleaseFactory> implements ReleaseFactoryService {
}

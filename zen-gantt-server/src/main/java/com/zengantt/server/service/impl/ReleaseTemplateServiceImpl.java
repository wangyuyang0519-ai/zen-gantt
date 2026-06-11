package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseTemplate;
import com.zengantt.server.mapper.local.ReleaseTemplateMapper;
import com.zengantt.server.service.ReleaseTemplateService;
import org.springframework.stereotype.Service;

/**
 * 发布文档模板服务实现（本地数据源）
 */
@Service
public class ReleaseTemplateServiceImpl extends ServiceImpl<ReleaseTemplateMapper, ReleaseTemplate> implements ReleaseTemplateService {
}

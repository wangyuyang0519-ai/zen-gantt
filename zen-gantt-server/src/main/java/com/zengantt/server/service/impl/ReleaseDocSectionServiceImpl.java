package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseDocSection;
import com.zengantt.server.mapper.local.ReleaseDocSectionMapper;
import com.zengantt.server.service.ReleaseDocSectionService;
import org.springframework.stereotype.Service;

/**
 * 发布文档章节服务实现（本地数据源）
 */
@Service
public class ReleaseDocSectionServiceImpl extends ServiceImpl<ReleaseDocSectionMapper, ReleaseDocSection> implements ReleaseDocSectionService {
}

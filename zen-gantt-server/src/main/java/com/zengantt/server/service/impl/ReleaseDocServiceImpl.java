package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseDoc;
import com.zengantt.server.mapper.local.ReleaseDocMapper;
import com.zengantt.server.service.ReleaseDocService;
import org.springframework.stereotype.Service;

/**
 * 发布文档服务实现（本地数据源）
 */
@Service
public class ReleaseDocServiceImpl extends ServiceImpl<ReleaseDocMapper, ReleaseDoc> implements ReleaseDocService {
}

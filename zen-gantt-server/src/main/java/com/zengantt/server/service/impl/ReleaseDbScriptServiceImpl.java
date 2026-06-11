package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseDbScript;
import com.zengantt.server.mapper.local.ReleaseDbScriptMapper;
import com.zengantt.server.service.ReleaseDbScriptService;
import org.springframework.stereotype.Service;

/**
 * 数据库脚本服务实现（本地数据源）
 */
@Service
public class ReleaseDbScriptServiceImpl extends ServiceImpl<ReleaseDbScriptMapper, ReleaseDbScript> implements ReleaseDbScriptService {
}

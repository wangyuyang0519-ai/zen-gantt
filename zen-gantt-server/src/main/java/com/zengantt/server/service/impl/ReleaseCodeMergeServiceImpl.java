package com.zengantt.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.local.ReleaseCodeMerge;
import com.zengantt.server.mapper.local.ReleaseCodeMergeMapper;
import com.zengantt.server.service.ReleaseCodeMergeService;
import org.springframework.stereotype.Service;

/**
 * 代码合并进度服务实现（本地数据源）
 */
@Service
public class ReleaseCodeMergeServiceImpl extends ServiceImpl<ReleaseCodeMergeMapper, ReleaseCodeMerge> implements ReleaseCodeMergeService {
}

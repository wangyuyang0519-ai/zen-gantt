package com.zengantt.server.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.zen.Story;
import com.zengantt.server.mapper.zen.StoryMapper;
import com.zengantt.server.service.StoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 需求服务实现（禅道数据源）
 */
@Service
@DS("zentao")
public class StoryServiceImpl extends ServiceImpl<StoryMapper, Story> implements StoryService {

    @Override
    public List<Story> list(Wrapper<Story> queryWrapper) {
        return getBaseMapper().selectList(queryWrapper);
    }

    public Page<Story> page(Page<Story> page, Wrapper<Story> queryWrapper) {
        return getBaseMapper().selectPage(page, queryWrapper);
    }
}

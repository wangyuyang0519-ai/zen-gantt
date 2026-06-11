package com.zengantt.server.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.zen.Task;
import com.zengantt.server.mapper.zen.TaskMapper;
import com.zengantt.server.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 任务服务实现（禅道数据源）
 */
@Service
@DS("zentao")
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Override
    public List<Task> list(Wrapper<Task> queryWrapper) {
        return getBaseMapper().selectList(queryWrapper);
    }

    public Page<Task> page(Page<Task> page, Wrapper<Task> queryWrapper) {
        return getBaseMapper().selectPage(page, queryWrapper);
    }
}

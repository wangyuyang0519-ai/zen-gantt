package com.zengantt.server.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zengantt.server.entity.zen.Task;

import java.util.List;

/**
 * 任务服务接口
 */
public interface TaskService extends IService<Task> {

    /**
     * 查询列表（显式声明以便 AOP 拦截 @DS）
     */
    List<Task> list(Wrapper<Task> queryWrapper);

    /**
     * 分页查询（显式声明以便 AOP 拦截 @DS）
     */
    Page<Task> page(Page<Task> page, Wrapper<Task> queryWrapper);
}

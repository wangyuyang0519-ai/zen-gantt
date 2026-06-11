package com.zengantt.server.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zengantt.server.entity.zen.Story;

import java.util.List;

/**
 * 需求服务接口
 */
public interface StoryService extends IService<Story> {

    /**
     * 查询列表（显式声明以便 AOP 拦截 @DS）
     */
    List<Story> list(Wrapper<Story> queryWrapper);

    /**
     * 分页查询（显式声明以便 AOP 拦截 @DS）
     */
    Page<Story> page(Page<Story> page, Wrapper<Story> queryWrapper);
}

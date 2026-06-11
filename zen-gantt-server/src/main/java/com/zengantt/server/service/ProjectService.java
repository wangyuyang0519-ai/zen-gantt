package com.zengantt.server.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zengantt.server.entity.zen.Project;

import java.util.List;

/**
 * 项目服务接口
 */
public interface ProjectService extends IService<Project> {

    /**
     * 查询列表（显式声明以便 AOP 拦截 @DS）
     */
    List<Project> list(Wrapper<Project> queryWrapper);
}

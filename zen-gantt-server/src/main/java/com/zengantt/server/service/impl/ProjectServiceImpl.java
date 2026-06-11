package com.zengantt.server.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.zen.Project;
import com.zengantt.server.mapper.zen.ProjectMapper;
import com.zengantt.server.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 项目服务实现（禅道数据源）
 */
@Service
@DS("zentao")
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Override
    public List<Project> list(Wrapper<Project> queryWrapper) {
        return getBaseMapper().selectList(queryWrapper);
    }
}

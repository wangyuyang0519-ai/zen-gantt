package com.zengantt.server.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zengantt.server.entity.zen.Product;

import java.util.List;

/**
 * 产品服务接口
 */
public interface ProductService extends IService<Product> {

    /**
     * 查询列表（显式声明以便 AOP 拦截 @DS）
     */
    List<Product> list(Wrapper<Product> queryWrapper);
}

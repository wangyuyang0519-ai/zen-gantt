package com.zengantt.server.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zengantt.server.entity.zen.Product;
import com.zengantt.server.mapper.zen.ProductMapper;
import com.zengantt.server.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 产品服务实现（禅道数据源）
 */
@Service
@DS("zentao")
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public List<Product> list(Wrapper<Product> queryWrapper) {
        return getBaseMapper().selectList(queryWrapper);
    }
}

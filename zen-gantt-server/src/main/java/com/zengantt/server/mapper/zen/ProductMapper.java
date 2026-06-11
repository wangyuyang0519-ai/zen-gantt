package com.zengantt.server.mapper.zen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zengantt.server.entity.zen.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品 Mapper（禅道数据源）
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}

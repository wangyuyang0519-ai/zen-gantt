package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zengantt.server.dto.response.Result;
import com.zengantt.server.entity.zen.Product;
import com.zengantt.server.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 产品管理接口
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 获取产品列表
     */
    @GetMapping
    @DS("zentao")
    public Result<List<Product>> list() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getDeleted, "0");
        wrapper.orderByDesc(Product::getId);
        List<Product> list = productService.list(wrapper);
        return Result.success(list);
    }
}

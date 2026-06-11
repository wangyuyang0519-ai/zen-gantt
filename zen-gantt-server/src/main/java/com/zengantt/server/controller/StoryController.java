package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zengantt.server.dto.request.StoryQueryRequest;
import com.zengantt.server.dto.response.Result;
import com.zengantt.server.dto.response.StoryDTO;
import com.zengantt.server.entity.zen.Product;
import com.zengantt.server.entity.zen.Story;
import com.zengantt.server.service.ProductService;
import com.zengantt.server.service.StoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 需求管理接口
 */
@RestController
@RequestMapping("/api/v1/stories")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;
    private final ProductService productService;

    /**
     * 获取需求列表（支持分页和筛选）
     */
    @GetMapping
    @DS("zentao")
    public Result<Page<StoryDTO>> list(StoryQueryRequest request) {
        LambdaQueryWrapper<Story> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Story::getDeleted, "0");

        if (request.getProductId() != null) {
            wrapper.eq(Story::getProduct, request.getProductId());
        }
        if (request.getStatus() != null && !request.getStatus().isEmpty()) {
            wrapper.eq(Story::getStatus, request.getStatus());
        }
        if (request.getStage() != null && !request.getStage().isEmpty()) {
            wrapper.eq(Story::getStage, request.getStage());
        }
        if (request.getPri() != null) {
            wrapper.eq(Story::getPri, request.getPri());
        }
        if (request.getAssignedTo() != null && !request.getAssignedTo().isEmpty()) {
            wrapper.eq(Story::getAssignedTo, request.getAssignedTo());
        }
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            wrapper.like(Story::getTitle, request.getKeyword());
        }
        if (request.getStartDate() != null && !request.getStartDate().isEmpty()) {
            wrapper.ge(Story::getOpenedDate, request.getStartDate() + " 00:00:00");
        }
        if (request.getEndDate() != null && !request.getEndDate().isEmpty()) {
            wrapper.le(Story::getOpenedDate, request.getEndDate() + " 23:59:59");
        }

        wrapper.orderByDesc(Story::getId);
        Page<Story> pageResult = storyService.page(new Page<>(request.getPage(), request.getSize()), wrapper);

        // 查询关联的产品信息
        List<Integer> productIds = pageResult.getRecords().stream()
                .map(Story::getProduct)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, Product> productMap = productIds.isEmpty() ? java.util.Collections.emptyMap() :
                productService.listByIds(productIds)
                        .stream()
                        .collect(Collectors.toMap(Product::getId, p -> p));

        // 转换为 DTO
        List<StoryDTO> dtoList = pageResult.getRecords().stream().map(story -> {
            StoryDTO dto = new StoryDTO();
            BeanUtils.copyProperties(story, dto);
            Product product = productMap.get(story.getProduct());
            if (product != null) {
                StoryDTO.ProductInfo pi = new StoryDTO.ProductInfo();
                pi.setId(product.getId());
                pi.setName(product.getName());
                dto.setProduct(pi);
            }
            return dto;
        }).collect(Collectors.toList());

        Page<StoryDTO> result = new Page<>();
        result.setRecords(dtoList);
        result.setTotal(pageResult.getTotal());
        result.setSize(pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setPages(pageResult.getPages());

        return Result.success(result);
    }

    /**
     * 获取需求详情
     */
    @GetMapping("/{id}")
    @DS("zentao")
    public Result<Story> detail(@PathVariable Integer id) {
        Story story = storyService.getById(id);
        return Result.success(story);
    }

    /**
     * 获取需求统计概览
     */
    @GetMapping("/statistics/overview")
    @DS("zentao")
    public Result<Object> statisticsOverview() {
        // TODO: 实现统计逻辑
        return Result.success();
    }
}

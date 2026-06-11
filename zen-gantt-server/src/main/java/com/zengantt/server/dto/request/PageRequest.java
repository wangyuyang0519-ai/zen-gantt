package com.zengantt.server.dto.request;

import lombok.Data;

/**
 * 分页请求基类
 */
@Data
public class PageRequest {

    private Long page = 1L;
    private Long size = 20L;
}

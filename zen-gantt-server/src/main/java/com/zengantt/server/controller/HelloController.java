package com.zengantt.server.controller;

import com.zengantt.server.dto.response.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查 / 联调测试接口
 */
@RestController
@RequestMapping("/api/v1")
public class HelloController {

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("time", LocalDateTime.now().toString());
        data.put("service", "zen-gantt-server");
        return Result.success(data);
    }
}

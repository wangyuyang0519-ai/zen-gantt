package com.zengantt.server;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 禅道需求可视化管理系统 - 启动类
 */
@SpringBootApplication(exclude = DruidDataSourceAutoConfigure.class)
@EnableScheduling
@MapperScan("com.zengantt.server.mapper")
public class ZenGanttApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZenGanttApplication.class, args);
    }
}

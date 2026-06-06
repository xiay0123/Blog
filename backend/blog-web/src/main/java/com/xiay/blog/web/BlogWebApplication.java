package com.xiay.blog.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@ComponentScan({"com.xiay.blog.*"})// 多模块项目中，必需手动指定扫描 com.xiay.blog 包下面的所有类
@SpringBootApplication
@EnableScheduling // 启用定时任务
public class BlogWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlogWebApplication.class, args);
    }

}

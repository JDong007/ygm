package com.ygm.resource;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 约个喵 · 资源服务（端口 9212，注册名 ygm-resource）
 */
@EnableDubbo
@SpringBootApplication
public class YgmResourceApplication {

    /**
     * 启动入口。
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmResourceApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

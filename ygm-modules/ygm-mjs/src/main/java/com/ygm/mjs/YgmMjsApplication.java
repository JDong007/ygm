package com.ygm.mjs;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 约个喵 · 喵洁士服务（端口 9212，注册名 ygm-mjs）
 */
@EnableDubbo
@SpringBootApplication
@MapperScan("com.ygm.mjs.mapper")
public class YgmMjsApplication {

    /**
     * 喵洁士服务启动入口。
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmMjsApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

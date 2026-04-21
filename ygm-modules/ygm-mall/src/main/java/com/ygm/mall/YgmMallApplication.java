package com.ygm.mall;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 约个喵 · 商城服务（端口见 Nacos ygm-mall.yml，注册名 ygm-mall）
 */
@EnableDubbo
@EnableScheduling
@SpringBootApplication
@MapperScan("com.ygm.mall.mapper")
public class YgmMallApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmMallApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

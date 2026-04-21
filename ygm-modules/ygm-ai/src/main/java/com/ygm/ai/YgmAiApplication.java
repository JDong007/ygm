package com.ygm.ai;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 约个喵 · AI 服务（端口 9215，注册名 ygm-ai）
 */
@EnableDubbo
@EnableScheduling
@SpringBootApplication
@MapperScan("com.ygm.ai.mapper")
public class YgmAiApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmAiApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

package com.ygm.ai;

import com.ygm.ai.config.YgmAiProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 约个喵 · AI 服务（端口 9215，注册名 ygm-ai）
 */
@EnableDubbo
@EnableConfigurationProperties(YgmAiProperties.class)
@SpringBootApplication
public class YgmAiApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmAiApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

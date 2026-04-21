package com.ygm.social;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 约个喵 · 喵友圈服务（端口 9214，注册名 ygm-social）
 */
@EnableDubbo
@MapperScan("com.ygm.social.mapper")
@SpringBootApplication
public class YgmSocialApplication {

    /**
     * 启动入口。
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmSocialApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

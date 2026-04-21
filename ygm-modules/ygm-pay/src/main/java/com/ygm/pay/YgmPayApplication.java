package com.ygm.pay;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 约个喵 · 支付服务（端口 9206，注册名 ygm-pay）
 */
@EnableDubbo
@SpringBootApplication
@MapperScan("com.ygm.pay.mapper")
public class YgmPayApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmPayApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

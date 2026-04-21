package com.ygm.order;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 约个喵 · 订单服务（端口 9213，注册名 ygm-order）
 */
@EnableDubbo
@SpringBootApplication
@MapperScan("com.ygm.order.mapper")
public class YgmOrderApplication {

    /**
     * 启动入口；启用缓冲型 {@link BufferingApplicationStartup} 便于观测启动阶段耗时。
     */
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(YgmOrderApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
    }
}

package org.ygm.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;

/**
 * 约个喵 - 用户服务启动类
 * 端口：9211
 */
@EnableDubbo
@SpringBootApplication
@MapperScan("org.dromara.ygm.**.mapper")
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(UserServiceApplication.class);
        application.setApplicationStartup(new BufferingApplicationStartup(2048));
        application.run(args);
        System.out.println("约个喵 - 用户服务启动成功！");
    }
}

package com.ygm.user.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc 分组：约个喵用户域 C 端接口（含猫咪档案、地址等）。
 */
@Configuration
public class SpringDocGroupConfig {

    @Bean
    public GroupedOpenApi ygmUserAppApi() {
        return GroupedOpenApi.builder()
            .group("ygm-user-app")
            .displayName("约个喵-用户扩展")
            .packagesToScan("com.ygm.user.controller")
            .build();
    }
}

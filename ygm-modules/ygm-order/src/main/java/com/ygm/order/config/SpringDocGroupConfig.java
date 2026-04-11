package com.ygm.order.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc 分组：约个喵订单 C 端接口。
 */
@Configuration
public class SpringDocGroupConfig {

    @Bean
    public GroupedOpenApi ygmOrderAppApi() {
        return GroupedOpenApi.builder()
            .group("ygm-order")
            .displayName("约个喵-订单")
            .packagesToScan("com.ygm.order.controller")
            .build();
    }
}

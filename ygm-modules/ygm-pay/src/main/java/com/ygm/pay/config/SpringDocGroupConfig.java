package com.ygm.pay.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocGroupConfig {

    @Bean
    public GroupedOpenApi ygmPayApi() {
        return GroupedOpenApi.builder()
            .group("ygm-pay")
            .displayName("约个喵-支付")
            .packagesToScan("com.ygm.pay.controller")
            .build();
    }
}

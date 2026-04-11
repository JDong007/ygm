package com.ygm.ai.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc 分组：AI 猫咪评分接口。
 */
@Configuration
public class SpringDocGroupConfig {

    @Bean
    public GroupedOpenApi ygmAiAppApi() {
        return GroupedOpenApi.builder()
            .group("ygm-ai")
            .displayName("约个喵-AI评分")
            .packagesToScan("com.ygm.ai.controller")
            .build();
    }
}

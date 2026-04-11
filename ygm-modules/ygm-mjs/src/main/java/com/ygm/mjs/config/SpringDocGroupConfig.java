package com.ygm.mjs.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc 分组：约个喵喵洁士 C 端接口。
 */
@Configuration
public class SpringDocGroupConfig {

    @Bean
    public GroupedOpenApi ygmMjsAppApi() {
        return GroupedOpenApi.builder()
            .group("ygm-mjs")
            .displayName("约个喵-喵洁士")
            .packagesToScan("com.ygm.mjs.controller")
            .build();
    }
}

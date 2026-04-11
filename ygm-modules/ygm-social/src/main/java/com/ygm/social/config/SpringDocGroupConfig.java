package com.ygm.social.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc 分组：喵友圈 C 端接口。
 */
@Configuration
public class SpringDocGroupConfig {

    @Bean
    public GroupedOpenApi ygmSocialAppApi() {
        return GroupedOpenApi.builder()
            .group("ygm-social")
            .displayName("约个喵-喵友圈")
            .packagesToScan("com.ygm.social.controller")
            .build();
    }
}

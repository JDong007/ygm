package com.ygm.common.ai.config;

import com.ygm.common.ai.dashscope.DashScopeCatScoreService;
import com.ygm.common.ai.dashscope.DashScopeReportImageService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

/**
 * 注册 DashScope 猫咪评分与报告图服务（依赖 Spring AI Alibaba 自动配置的 {@link ChatModel} / {@link ImageModel}）。
 */
@AutoConfiguration
@ConditionalOnClass(ChatModel.class)
public class DashScopeAiAutoConfiguration {

    @Bean
    @ConditionalOnBean(ChatModel.class)
    public DashScopeCatScoreService dashScopeCatScoreService(
        ChatModel chatModel,
        @Value("${spring.ai.dashscope.chat.options.model:qwen3.6-plus}") String chatModelName) {
        return new DashScopeCatScoreService(chatModel, chatModelName);
    }

    @Bean
    @ConditionalOnBean(ImageModel.class)
    public DashScopeReportImageService dashScopeReportImageService(
        ImageModel imageModel,
        @Value("${spring.ai.dashscope.image.options.model:wanx-v1}") String imageModelName,
        @Value("${spring.ai.dashscope.image.options.n:1}") int imageN,
        @Value("${spring.ai.dashscope.image.options.style:<auto>}") String imageStyle,
        @Value("${spring.ai.dashscope.image.options.size:1024*1024}") String imageSize) {
        return new DashScopeReportImageService(imageModel, imageModelName, imageN, imageStyle, imageSize);
    }
}

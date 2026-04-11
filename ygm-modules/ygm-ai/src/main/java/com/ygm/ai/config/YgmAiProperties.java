package com.ygm.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * AI 评分相关可配置项；视觉 HTTP 与报告 URL 前缀可由 Nacos 覆盖。
 */
@Data
@ConfigurationProperties(prefix = "ygm.ai")
public class YgmAiProperties {

    /** 为 true 时尝试调用 {@link #visionApiUrl}（需自行处理鉴权/失败回退） */
    private boolean visionHttpEnabled = false;
    /** 第三方视觉评分 HTTP 入口（环境变量注入，勿写死密钥） */
    private String visionApiUrl = "";
    /** 报告卡片访问前缀，真实环境对接 OSS 后替换 */
    private String reportCardBaseUrl = "https://cdn.example.invalid/ygm-ai/report/";
}

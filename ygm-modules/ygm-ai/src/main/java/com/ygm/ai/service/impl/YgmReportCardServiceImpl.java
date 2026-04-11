package com.ygm.ai.service.impl;

import com.ygm.ai.config.YgmAiProperties;
import com.ygm.ai.domain.YgmAiScore;
import com.ygm.ai.service.IYgmReportCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 报告卡片 URL：当前为前缀 + 记录 ID；接入 OSS 后在此上传 HTML/图片并返回公网地址。
 */
@Service
@RequiredArgsConstructor
public class YgmReportCardServiceImpl implements IYgmReportCardService {

    private final YgmAiProperties properties;

    @Override
    public String buildReportCardUrl(YgmAiScore score) {
        String base = properties.getReportCardBaseUrl();
        if (base == null || base.isBlank()) {
            base = "https://cdn.example.invalid/ygm-ai/report/";
        }
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        return base + score.getId() + ".html";
    }
}

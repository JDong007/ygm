package com.ygm.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.ygm.ai.domain.AiScore;
import com.ygm.ai.service.IReportCardService;
import com.ygm.common.ai.dashscope.DashScopeReportImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * 报告卡片 URL：存在 {@link DashScopeReportImageService} 时尝试文生图；否则回退占位页。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportCardServiceImpl implements IReportCardService {

    private static final String DEFAULT_REPORT_CARD_BASE = "https://cdn.example.invalid/ygm-ai/report/";

    private final ObjectProvider<DashScopeReportImageService> reportImageService;

    @Override
    public String buildReportCardUrl(AiScore score) {
        DashScopeReportImageService imageSvc = reportImageService.getIfAvailable();
        if (imageSvc != null) {
            try {
                String prompt = buildWanxPrompt(score);
                String url = imageSvc.generateReportImageUrl(prompt);
                if (StrUtil.isNotBlank(url)) {
                    return url.trim();
                }
            } catch (Exception e) {
                log.warn("报告图生成失败，使用占位 URL: {}", e.getMessage());
            }
        }
        return buildPlaceholderReportUrl(score);
    }

    private static String buildPlaceholderReportUrl(AiScore score) {
        String base = DEFAULT_REPORT_CARD_BASE;
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        return base + score.getId() + ".html";
    }

    private static String buildWanxPrompt(AiScore s) {
        int o = s.getOverallScore() != null ? s.getOverallScore() : 0;
        int a = s.getAppearanceScore() != null ? s.getAppearanceScore() : 0;
        int c = s.getCutenessScore() != null ? s.getCutenessScore() : 0;
        int h = s.getHealthScore() != null ? s.getHealthScore() : 0;
        int act = s.getActivityScore() != null ? s.getActivityScore() : 0;
        String hint = StrUtil.nullToDefault(s.getBreedRankHint(), "").trim();
        if (hint.length() > 120) {
            hint = hint.substring(0, 120);
        }
        String tip = StrUtil.isBlank(hint) ? "萌力满满" : hint;
        return ("约个喵 AI 猫咪评分成绩单，扁平插画，暖色渐变背景，圆角卡片排版，"
            + "中央大字「综合分 %d」，周围四个标签：颜值 %d、可爱度 %d、健康度 %d、活力 %d，"
            + "底部趣味点评：%s，卡通猫咪剪影或爪印装饰，无真人肖像，无恐怖元素，高清，适合手机分享")
            .formatted(o, a, c, h, act, tip);
    }
}

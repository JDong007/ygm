package com.ygm.ai.service;

import com.ygm.ai.domain.YgmAiScore;

/**
 * 生成分享用报告卡片访问地址（占位实现：拼接 baseUrl + 主键；后续可换模板渲染 + OSS）。
 */
public interface IYgmReportCardService {

    /**
     * 根据已落库的评分记录生成可分享的 {@code report_card_url}。
     */
    String buildReportCardUrl(YgmAiScore score);
}

package com.ygm.common.ai.model;

/**
 * 多模态猫咪评分解析结果。
 */
public record CatAiScoreDimensions(
    int appearanceScore,
    int cutenessScore,
    int healthScore,
    int activityScore,
    int overallScore,
    String breedRankHint
) {}

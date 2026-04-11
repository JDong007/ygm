package com.ygm.ai.service;

import com.ygm.ai.domain.YgmAiScore;

/**
 * 猫咪照片 AI 评分与双记录对比。
 */
public interface IYgmCatScoreService {

    /**
     * 对单张照片打分并落库，写入四维分、综合分、品种提示与报告 URL。
     */
    YgmAiScore score(Long userId, Long catId, String photoUrl);

    /**
     * 对比两条已存在的评分记录（须同属当前用户），更新双方的 {@code compare_result}。
     */
    void compare(Long userId, Long scoreIdLeft, Long scoreIdRight);
}

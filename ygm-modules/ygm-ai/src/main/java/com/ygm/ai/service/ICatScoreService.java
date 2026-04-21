package com.ygm.ai.service;

import com.ygm.ai.domain.AiScore;

/**
 * 猫咪照片 AI 评分与双记录对比。
 */
public interface ICatScoreService {

    /**
     * 对单张照片打分并落库，写入四维分、综合分、品种提示与报告 URL。
     */
    AiScore score(Long userId, Long catId, String photoUrl);

    /**
     * 使用本地上传的图片字节打分并落库（multipart）；{@code photoUrl} 字段写入可追溯占位标识，非外链。
     */
    AiScore scoreUploadedImage(Long userId, Long catId, byte[] imageBytes, String contentType);

    /**
     * 对比两条已存在的评分记录（须同属当前用户），更新双方的 {@code compare_result}。
     */
    void compare(Long userId, Long scoreIdLeft, Long scoreIdRight);
}

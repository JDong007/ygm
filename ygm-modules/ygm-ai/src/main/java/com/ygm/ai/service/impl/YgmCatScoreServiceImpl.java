package com.ygm.ai.service.impl;

import com.ygm.ai.config.YgmAiProperties;
import com.ygm.ai.domain.YgmAiScore;
import com.ygm.ai.mapper.YgmAiScoreMapper;
import com.ygm.ai.service.IYgmCatScoreService;
import com.ygm.ai.service.IYgmReportCardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 评分主流程：默认用图片 URL 确定性伪随机分；{@link YgmAiProperties#isVisionHttpEnabled()} 为 true 时可扩展 HTTP 调用。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YgmCatScoreServiceImpl implements IYgmCatScoreService {

    private final YgmAiScoreMapper aiScoreMapper;
    private final IYgmReportCardService reportCardService;
    private final YgmAiProperties aiProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public YgmAiScore score(Long userId, Long catId, String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            throw new ServiceException("请提供图片地址 photoUrl");
        }
        try {
            URI.create(photoUrl.trim());
        } catch (Exception e) {
            throw new ServiceException("图片地址格式无效");
        }
        if (aiProperties.isVisionHttpEnabled() && aiProperties.getVisionApiUrl() != null
            && !aiProperties.getVisionApiUrl().isBlank()) {
            log.info("视觉 HTTP 已开启，当前版本仍使用本地演示分；请接入 {} 后替换实现", aiProperties.getVisionApiUrl());
        }
        int appearance = dimScore(photoUrl, 1);
        int cuteness = dimScore(photoUrl, 2);
        int health = dimScore(photoUrl, 3);
        int activity = dimScore(photoUrl, 4);
        int overall = Math.round((appearance + cuteness + health + activity) / 4.0f);

        YgmAiScore row = new YgmAiScore();
        row.setUserId(userId);
        row.setCatId(catId);
        row.setPhotoUrl(photoUrl.trim());
        row.setAppearanceScore(appearance);
        row.setCutenessScore(cuteness);
        row.setHealthScore(health);
        row.setActivityScore(activity);
        row.setOverallScore(overall);
        row.setBreedRankHint("演示数据：综合分前" + (10 + Math.floorMod(Objects.hash(photoUrl), 21)) + "%区间");
        row.setCreatedAt(LocalDateTime.now());
        aiScoreMapper.insert(row);
        row.setReportCardUrl(reportCardService.buildReportCardUrl(row));
        aiScoreMapper.updateById(row);
        return aiScoreMapper.selectById(row.getId());
    }

    /**
     * 由 URL + 维度盐生成 60–98 的稳定整数，便于无第三方 API 时联调演示。
     */
    private static int dimScore(String photoUrl, int salt) {
        return 60 + Math.floorMod(Objects.hash(photoUrl, salt), 39);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void compare(Long userId, Long scoreIdLeft, Long scoreIdRight) {
        if (scoreIdLeft == null || scoreIdRight == null || scoreIdLeft.equals(scoreIdRight)) {
            throw new ServiceException("请选择两条不同的评分记录");
        }
        YgmAiScore left = aiScoreMapper.selectById(scoreIdLeft);
        YgmAiScore right = aiScoreMapper.selectById(scoreIdRight);
        if (left == null || right == null) {
            throw new ServiceException("评分记录不存在");
        }
        if (!left.getUserId().equals(userId) || !right.getUserId().equals(userId)) {
            throw new ServiceException("仅能对比本人发起的评分");
        }
        int lo = left.getOverallScore() != null ? left.getOverallScore() : 0;
        int ro = right.getOverallScore() != null ? right.getOverallScore() : 0;
        String msg;
        if (lo > ro) {
            msg = "本场对比：记录#" + left.getId() + " 综合分更高（" + lo + " vs " + ro + "）";
        } else if (ro > lo) {
            msg = "本场对比：记录#" + right.getId() + " 综合分更高（" + ro + " vs " + lo + "）";
        } else {
            msg = "本场对比：两条记录综合分相同（" + lo + "）";
        }
        left.setCompareResult(msg);
        right.setCompareResult(msg);
        aiScoreMapper.updateById(left);
        aiScoreMapper.updateById(right);
    }
}

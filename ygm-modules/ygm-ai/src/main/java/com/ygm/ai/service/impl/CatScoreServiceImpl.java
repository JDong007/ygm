package com.ygm.ai.service.impl;

import cn.hutool.core.date.DateUtil;
import com.ygm.ai.domain.AiScore;
import com.ygm.ai.mapper.AiScoreMapper;
import com.ygm.ai.service.ICatScoreService;
import com.ygm.ai.service.IReportCardService;
import com.ygm.common.ai.dashscope.DashScopeCatScoreService;
import com.ygm.common.ai.model.CatAiScoreDimensions;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * 评分主流程：存在 DashScope {@link DashScopeCatScoreService}（即已配置 Spring AI ChatModel）时走多模态模型；否则使用演示分。
 */
@Service
@RequiredArgsConstructor
public class CatScoreServiceImpl implements ICatScoreService {

    private static final int MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
        "image/jpeg", "image/png", "image/webp"
    );

    private final AiScoreMapper aiScoreMapper;
    private final IReportCardService reportCardService;
    private final ObjectProvider<DashScopeCatScoreService> dashScopeCatScoreService;
    private final CatScoreTransactionalHelper catScoreTransactionalHelper;

    @Override
    public AiScore score(Long userId, Long catId, String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            throw new ServiceException("请提供图片地址 photoUrl");
        }
        try {
            URI.create(photoUrl.trim());
        } catch (Exception e) {
            throw new ServiceException("图片地址格式无效");
        }
        DashScopeCatScoreService dash = dashScopeCatScoreService.getIfAvailable();
        boolean useDash = dash != null;

        int appearance;
        int cuteness;
        int health;
        int activity;
        int overall;
        String breedHint;

        if (useDash) {
            CatAiScoreDimensions dims = dash.scoreCatPhoto(photoUrl.trim());
            appearance = dims.appearanceScore();
            cuteness = dims.cutenessScore();
            health = dims.healthScore();
            activity = dims.activityScore();
            overall = dims.overallScore();
            breedHint = dims.breedRankHint();
        } else {
            appearance = dimScore(photoUrl, 1);
            cuteness = dimScore(photoUrl, 2);
            health = dimScore(photoUrl, 3);
            activity = dimScore(photoUrl, 4);
            overall = Math.round((appearance + cuteness + health + activity) / 4.0f);
            breedHint = "演示数据：综合分前" + (10 + Math.floorMod(Objects.hash(photoUrl), 21)) + "%区间";
        }

        AiScore row = new AiScore();
        row.setUserId(userId);
        row.setCatId(catId);
        row.setPhotoUrl(photoUrl.trim());
        row.setAppearanceScore(appearance);
        row.setCutenessScore(cuteness);
        row.setHealthScore(health);
        row.setActivityScore(activity);
        row.setOverallScore(overall);
        row.setBreedRankHint(breedHint);
        row.setCreatedAt(DateUtil.date());
        catScoreTransactionalHelper.insertScoreRow(row);
        String reportUrl = reportCardService.buildReportCardUrl(row);
        catScoreTransactionalHelper.updateReportCardUrl(row.getId(), reportUrl);
        return aiScoreMapper.selectById(row.getId());
    }

    @Override
    public AiScore scoreUploadedImage(Long userId, Long catId, byte[] imageBytes, String contentType) {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new ServiceException("请上传图片文件");
        }
        if (imageBytes.length > MAX_IMAGE_BYTES) {
            throw new ServiceException("图片过大，请压缩后重试（最大 10MB）");
        }
        MimeType mime = resolveImageMimeType(contentType);
        String photoRef = localUploadPhotoRef(imageBytes, mime);

        DashScopeCatScoreService dash = dashScopeCatScoreService.getIfAvailable();
        boolean useDash = dash != null;

        int appearance;
        int cuteness;
        int health;
        int activity;
        int overall;
        String breedHint;

        if (useDash) {
            CatAiScoreDimensions dims = dash.scoreCatPhotoBytes(imageBytes, mime);
            appearance = dims.appearanceScore();
            cuteness = dims.cutenessScore();
            health = dims.healthScore();
            activity = dims.activityScore();
            overall = dims.overallScore();
            breedHint = dims.breedRankHint();
        } else {
            appearance = dimScoreBytes(imageBytes, 1);
            cuteness = dimScoreBytes(imageBytes, 2);
            health = dimScoreBytes(imageBytes, 3);
            activity = dimScoreBytes(imageBytes, 4);
            overall = Math.round((appearance + cuteness + health + activity) / 4.0f);
            breedHint = "演示数据：综合分前" + (10 + Math.floorMod(Arrays.hashCode(imageBytes), 21)) + "%区间";
        }

        AiScore row = new AiScore();
        row.setUserId(userId);
        row.setCatId(catId);
        row.setPhotoUrl(photoRef);
        row.setAppearanceScore(appearance);
        row.setCutenessScore(cuteness);
        row.setHealthScore(health);
        row.setActivityScore(activity);
        row.setOverallScore(overall);
        row.setBreedRankHint(breedHint);
        row.setCreatedAt(DateUtil.date());
        catScoreTransactionalHelper.insertScoreRow(row);
        String reportUrl = reportCardService.buildReportCardUrl(row);
        catScoreTransactionalHelper.updateReportCardUrl(row.getId(), reportUrl);
        return aiScoreMapper.selectById(row.getId());
    }

    private static MimeType resolveImageMimeType(String contentType) {
        String raw = contentType != null ? contentType.trim().toLowerCase(Locale.ROOT) : "";
        if (!StringUtils.hasText(raw)) {
            return MimeTypeUtils.IMAGE_JPEG;
        }
        int semi = raw.indexOf(';');
        if (semi > 0) {
            raw = raw.substring(0, semi).trim();
        }
        if ("image/jpg".equals(raw)) {
            raw = "image/jpeg";
        }
        if (!ALLOWED_IMAGE_TYPES.contains(raw)) {
            throw new ServiceException("仅支持 JPEG、PNG、WebP 图片");
        }
        try {
            return MimeTypeUtils.parseMimeType(raw);
        } catch (Exception e) {
            throw new ServiceException("无法识别图片类型");
        }
    }

    private static String localUploadPhotoRef(byte[] bytes, MimeType mime) {
        String kind = "img";
        if (mime != null && mime.getSubtype() != null) {
            kind = mime.getSubtype();
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            String hex = HexFormat.of().formatHex(digest);
            return "local-upload:" + kind + ":" + hex.substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            return "local-upload:" + kind + ":" + Integer.toUnsignedString(Arrays.hashCode(bytes));
        }
    }

    private static int dimScore(String photoUrl, int salt) {
        return 60 + Math.floorMod(Objects.hash(photoUrl, salt), 39);
    }

    private static int dimScoreBytes(byte[] bytes, int salt) {
        return 60 + Math.floorMod(Arrays.hashCode(bytes) + salt * 31, 39);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void compare(Long userId, Long scoreIdLeft, Long scoreIdRight) {
        if (scoreIdLeft == null || scoreIdRight == null || scoreIdLeft.equals(scoreIdRight)) {
            throw new ServiceException("请选择两条不同的评分记录");
        }
        AiScore left = aiScoreMapper.selectById(scoreIdLeft);
        AiScore right = aiScoreMapper.selectById(scoreIdRight);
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

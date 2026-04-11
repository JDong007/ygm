package com.ygm.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.constants.SocialTargetType;
import com.ygm.social.domain.YgmLike;
import com.ygm.social.domain.YgmMoment;
import com.ygm.social.mapper.YgmLikeMapper;
import com.ygm.social.mapper.YgmMomentMapper;
import com.ygm.social.service.IYgmLikeService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 点赞逻辑：动态点赞时同步维护 {@code ygm_moment.like_count}。
 */
@Service
@RequiredArgsConstructor
public class YgmLikeServiceImpl implements IYgmLikeService {

    private final YgmLikeMapper likeMapper;
    private final YgmMomentMapper momentMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long userId, int targetType, Long targetId) {
        validateTarget(targetType, targetId);
        long exists = likeMapper.selectCount(Wrappers.<YgmLike>lambdaQuery()
            .eq(YgmLike::getUserId, userId)
            .eq(YgmLike::getTargetType, targetType)
            .eq(YgmLike::getTargetId, targetId));
        if (exists > 0) {
            return;
        }
        YgmLike row = new YgmLike();
        row.setUserId(userId);
        row.setTargetType(targetType);
        row.setTargetId(targetId);
        row.setCreatedAt(LocalDateTime.now());
        likeMapper.insert(row);
        if (targetType == SocialTargetType.LIKE_MOMENT) {
            bumpMomentLike(targetId, 1);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Long userId, int targetType, Long targetId) {
        int removed = likeMapper.delete(Wrappers.<YgmLike>lambdaQuery()
            .eq(YgmLike::getUserId, userId)
            .eq(YgmLike::getTargetType, targetType)
            .eq(YgmLike::getTargetId, targetId));
        if (removed > 0 && targetType == SocialTargetType.LIKE_MOMENT) {
            bumpMomentLike(targetId, -1);
        }
    }

    private void validateTarget(int targetType, Long targetId) {
        if (targetId == null || targetId <= 0) {
            throw new ServiceException("目标无效");
        }
        if (targetType == SocialTargetType.LIKE_MOMENT) {
            YgmMoment m = momentMapper.selectById(targetId);
            if (m == null || m.getDeletedAt() != null) {
                throw new ServiceException("动态不存在");
            }
        }
    }

    /**
     * 原子增减点赞数；减时避免负数。
     */
    private void bumpMomentLike(Long momentId, int delta) {
        momentMapper.update(null, Wrappers.<YgmMoment>lambdaUpdate()
            .setSql(delta > 0 ? "like_count = like_count + 1"
                : "like_count = GREATEST(0, like_count - 1)")
            .eq(YgmMoment::getId, momentId));
    }
}

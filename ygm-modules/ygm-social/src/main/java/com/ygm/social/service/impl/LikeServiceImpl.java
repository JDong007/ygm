package com.ygm.social.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.constants.SocialTargetType;
import com.ygm.social.domain.Comment;
import com.ygm.social.domain.Like;
import com.ygm.social.domain.Moment;
import com.ygm.social.mapper.CommentMapper;
import com.ygm.social.mapper.LikeMapper;
import com.ygm.social.mapper.MomentMapper;
import com.ygm.social.service.ILikeService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 点赞逻辑：动态点赞时同步维护 {@code ygm_moment.like_count}。
 */
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements ILikeService {

    private final LikeMapper likeMapper;
    private final MomentMapper momentMapper;
    private final CommentMapper commentMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long userId, int targetType, Long targetId) {
        validateTarget(targetType, targetId);
        long exists = likeMapper.selectCount(Wrappers.<Like>lambdaQuery()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetType, targetType)
            .eq(Like::getTargetId, targetId));
        if (exists > 0) {
            return;
        }
        Like row = new Like();
        row.setUserId(userId);
        row.setTargetType(targetType);
        row.setTargetId(targetId);
        row.setCreatedAt(DateUtil.date());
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
        int removed = likeMapper.delete(Wrappers.<Like>lambdaQuery()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetType, targetType)
            .eq(Like::getTargetId, targetId));
        if (removed > 0 && targetType == SocialTargetType.LIKE_MOMENT) {
            bumpMomentLike(targetId, -1);
        }
    }

    @Override
    public boolean hasLiked(Long userId, int targetType, Long targetId) {
        if (userId == null || userId <= 0 || targetId == null || targetId <= 0) {
            return false;
        }
        return likeMapper.selectCount(Wrappers.<Like>lambdaQuery()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetType, targetType)
            .eq(Like::getTargetId, targetId)) > 0;
    }

    @Override
    public Set<Long> listLikedMomentIds(Long userId, Collection<Long> momentIds) {
        if (userId == null || userId <= 0 || momentIds == null || momentIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<Long> ids = momentIds.stream().filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptySet();
        }
        List<Like> rows = likeMapper.selectList(Wrappers.<Like>lambdaQuery()
            .eq(Like::getUserId, userId)
            .eq(Like::getTargetType, SocialTargetType.LIKE_MOMENT)
            .in(Like::getTargetId, ids));
        return rows.stream().map(Like::getTargetId).collect(Collectors.toCollection(HashSet::new));
    }

    private void validateTarget(int targetType, Long targetId) {
        if (targetId == null || targetId <= 0) {
            throw new ServiceException("目标无效");
        }
        if (targetType == SocialTargetType.LIKE_MOMENT) {
            Moment m = momentMapper.selectById(targetId);
            if (m == null || m.getDeletedAt() != null) {
                throw new ServiceException("动态不存在");
            }
        } else if (targetType == SocialTargetType.LIKE_COMMENT) {
            Comment c = commentMapper.selectById(targetId);
            if (c == null) {
                throw new ServiceException("评论不存在");
            }
        }
    }

    /**
     * 原子增减点赞数；减时避免负数。
     */
    private void bumpMomentLike(Long momentId, int delta) {
        momentMapper.update(null, Wrappers.<Moment>lambdaUpdate()
            .setSql(delta > 0 ? "like_count = like_count + 1"
                : "like_count = GREATEST(0, like_count - 1)")
            .eq(Moment::getId, momentId));
    }
}

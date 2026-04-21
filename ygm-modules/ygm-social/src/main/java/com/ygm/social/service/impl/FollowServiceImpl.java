package com.ygm.social.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.domain.Follow;
import com.ygm.social.mapper.FollowMapper;
import com.ygm.social.service.IFollowService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link IFollowService} 实现。
 */
@Service
@RequiredArgsConstructor
public class FollowServiceImpl implements IFollowService {

    private final FollowMapper followMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long userId, int followType, Long targetId) {
        if (targetId == null || targetId <= 0) {
            throw new ServiceException("目标无效");
        }
        if (followType != 1 && followType != 2) {
            throw new ServiceException("关注类型无效");
        }
        long exists = followMapper.selectCount(Wrappers.<Follow>lambdaQuery()
            .eq(Follow::getUserId, userId)
            .eq(Follow::getFollowType, followType)
            .eq(Follow::getTargetId, targetId));
        if (exists > 0) {
            return;
        }
        Follow row = new Follow();
        row.setUserId(userId);
        row.setFollowType(followType);
        row.setTargetId(targetId);
        row.setCreatedAt(DateUtil.date());
        followMapper.insert(row);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long userId, int followType, Long targetId) {
        followMapper.delete(Wrappers.<Follow>lambdaQuery()
            .eq(Follow::getUserId, userId)
            .eq(Follow::getFollowType, followType)
            .eq(Follow::getTargetId, targetId));
    }
}

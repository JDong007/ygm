package com.ygm.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.domain.YgmFollow;
import com.ygm.social.mapper.YgmFollowMapper;
import com.ygm.social.service.IYgmFollowService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * {@link IYgmFollowService} 实现。
 */
@Service
@RequiredArgsConstructor
public class YgmFollowServiceImpl implements IYgmFollowService {

    private final YgmFollowMapper followMapper;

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
        long exists = followMapper.selectCount(Wrappers.<YgmFollow>lambdaQuery()
            .eq(YgmFollow::getUserId, userId)
            .eq(YgmFollow::getFollowType, followType)
            .eq(YgmFollow::getTargetId, targetId));
        if (exists > 0) {
            return;
        }
        YgmFollow row = new YgmFollow();
        row.setUserId(userId);
        row.setFollowType(followType);
        row.setTargetId(targetId);
        row.setCreatedAt(LocalDateTime.now());
        followMapper.insert(row);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long userId, int followType, Long targetId) {
        followMapper.delete(Wrappers.<YgmFollow>lambdaQuery()
            .eq(YgmFollow::getUserId, userId)
            .eq(YgmFollow::getFollowType, followType)
            .eq(YgmFollow::getTargetId, targetId));
    }
}

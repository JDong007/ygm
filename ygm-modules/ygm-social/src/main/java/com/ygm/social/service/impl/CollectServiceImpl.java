package com.ygm.social.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.domain.Moment;
import com.ygm.social.domain.MomentCollect;
import com.ygm.social.mapper.MomentCollectMapper;
import com.ygm.social.mapper.MomentMapper;
import com.ygm.social.service.ICollectService;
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
 * 收藏逻辑。
 */
@Service
@RequiredArgsConstructor
public class CollectServiceImpl implements ICollectService {

    private final MomentCollectMapper momentCollectMapper;
    private final MomentMapper momentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collect(Long userId, Long momentId) {
        validate(userId, momentId);
        long exists = momentCollectMapper.selectCount(Wrappers.<MomentCollect>lambdaQuery()
            .eq(MomentCollect::getUserId, userId)
            .eq(MomentCollect::getMomentId, momentId));
        if (exists > 0) {
            return;
        }
        MomentCollect row = new MomentCollect();
        row.setUserId(userId);
        row.setMomentId(momentId);
        row.setCreatedAt(DateUtil.date());
        momentCollectMapper.insert(row);
        bumpCollectCount(momentId, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uncollect(Long userId, Long momentId) {
        if (userId == null || momentId == null || momentId <= 0) {
            return;
        }
        int removed = momentCollectMapper.delete(Wrappers.<MomentCollect>lambdaQuery()
            .eq(MomentCollect::getUserId, userId)
            .eq(MomentCollect::getMomentId, momentId));
        if (removed > 0) {
            bumpCollectCount(momentId, -1);
        }
    }

    @Override
    public Set<Long> listCollectedMomentIds(Long userId, Collection<Long> momentIds) {
        if (userId == null || momentIds == null || momentIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<Long> ids = momentIds.stream().filter(id -> id != null && id > 0).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptySet();
        }
        List<MomentCollect> rows = momentCollectMapper.selectList(Wrappers.<MomentCollect>lambdaQuery()
            .eq(MomentCollect::getUserId, userId)
            .in(MomentCollect::getMomentId, ids));
        return rows.stream().map(MomentCollect::getMomentId).collect(Collectors.toCollection(HashSet::new));
    }

    private void validate(Long userId, Long momentId) {
        if (userId == null || userId <= 0) {
            throw new ServiceException("请先登录");
        }
        if (momentId == null || momentId <= 0) {
            throw new ServiceException("动态无效");
        }
        Moment m = momentMapper.selectById(momentId);
        if (m == null || m.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
    }

    private void bumpCollectCount(Long momentId, int delta) {
        momentMapper.update(null, Wrappers.<Moment>lambdaUpdate()
            .setSql(delta > 0 ? "collect_count = collect_count + 1"
                : "collect_count = GREATEST(0, collect_count - 1)")
            .eq(Moment::getId, momentId));
    }
}

package com.ygm.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.social.domain.YgmMoment;
import com.ygm.social.mapper.YgmMomentMapper;
import com.ygm.social.service.IYgmMomentService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * {@link IYgmMomentService} 实现。
 */
@Service
@RequiredArgsConstructor
public class YgmMomentServiceImpl implements IYgmMomentService {

    /** 与 DDL 一致：1 已通过审核 */
    private static final int AUDIT_PASSED = 1;

    private final YgmMomentMapper momentMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, YgmMoment body) {
        if (body.getContentType() == null) {
            body.setContentType(1);
        }
        body.setUserId(userId);
        body.setLikeCount(0);
        body.setCommentCount(0);
        body.setCollectCount(0);
        body.setViewCount(0);
        body.setContentLevel(1);
        // 无运营审核台时直接上线；后续可改为 0 待审
        body.setAuditStatus(AUDIT_PASSED);
        body.setDeletedAt(null);
        LocalDateTime now = LocalDateTime.now();
        body.setCreatedAt(now);
        body.setUpdatedAt(now);
        momentMapper.insert(body);
        return body.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<YgmMoment> feed(long pageNum, long pageSize) {
        return momentMapper.selectPage(
            new Page<>(pageNum, pageSize),
            Wrappers.<YgmMoment>lambdaQuery()
                .eq(YgmMoment::getAuditStatus, AUDIT_PASSED)
                .isNull(YgmMoment::getDeletedAt)
                .orderByDesc(YgmMoment::getCreatedAt));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public YgmMoment getVisible(Long id) {
        YgmMoment m = momentMapper.selectById(id);
        if (m == null || m.getDeletedAt() != null || !Objects.equals(m.getAuditStatus(), AUDIT_PASSED)) {
            throw new ServiceException("动态不存在或未展示");
        }
        return m;
    }
}

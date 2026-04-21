package com.ygm.social.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.social.domain.Moment;
import com.ygm.social.mapper.MomentMapper;
import com.ygm.social.service.IMomentService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Objects;

/**
 * {@link IMomentService} 实现。
 */
@Service
@RequiredArgsConstructor
public class MomentServiceImpl implements IMomentService {

    /** 与 DDL 一致：1 已通过审核 */
    private static final int AUDIT_PASSED = 1;

    private final MomentMapper momentMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, Moment body) {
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
        Date now = DateUtil.date();
        body.setCreatedAt(now);
        body.setUpdatedAt(now);
        momentMapper.insert(body);
        return body.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<Moment> feed(long pageNum, long pageSize) {
        return momentMapper.selectPage(
            new Page<>(pageNum, pageSize),
            Wrappers.<Moment>lambdaQuery()
                .eq(Moment::getAuditStatus, AUDIT_PASSED)
                .isNull(Moment::getDeletedAt)
                .orderByDesc(Moment::getCreatedAt));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Moment getVisible(Long id) {
        Moment m = momentMapper.selectById(id);
        if (m == null || m.getDeletedAt() != null || !Objects.equals(m.getAuditStatus(), AUDIT_PASSED)) {
            throw new ServiceException("动态不存在或未展示");
        }
        return m;
    }
}

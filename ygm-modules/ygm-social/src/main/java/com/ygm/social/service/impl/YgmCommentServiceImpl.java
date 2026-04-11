package com.ygm.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.domain.YgmComment;
import com.ygm.social.domain.YgmMoment;
import com.ygm.social.mapper.YgmCommentMapper;
import com.ygm.social.mapper.YgmMomentMapper;
import com.ygm.social.service.IYgmCommentService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论写入并维护 {@code ygm_moment.comment_count}。
 */
@Service
@RequiredArgsConstructor
public class YgmCommentServiceImpl implements IYgmCommentService {

    private final YgmCommentMapper commentMapper;
    private final YgmMomentMapper momentMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(Long userId, YgmComment body) {
        if (body.getMomentId() == null) {
            throw new ServiceException("缺少动态 ID");
        }
        YgmMoment m = momentMapper.selectById(body.getMomentId());
        if (m == null || m.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        body.setUserId(userId);
        body.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(body);
        momentMapper.update(null, Wrappers.<YgmMoment>lambdaUpdate()
            .setSql("comment_count = comment_count + 1")
            .eq(YgmMoment::getId, body.getMomentId()));
        return body.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<YgmComment> listByMoment(Long momentId) {
        return commentMapper.selectList(Wrappers.<YgmComment>lambdaQuery()
            .eq(YgmComment::getMomentId, momentId)
            .orderByAsc(YgmComment::getCreatedAt));
    }
}

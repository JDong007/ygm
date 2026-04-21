package com.ygm.social.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.social.domain.Comment;
import com.ygm.social.domain.Moment;
import com.ygm.social.mapper.CommentMapper;
import com.ygm.social.mapper.MomentMapper;
import com.ygm.social.service.ICommentService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 评论写入并维护 {@code ygm_moment.comment_count}。
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements ICommentService {

    private final CommentMapper commentMapper;
    private final MomentMapper momentMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(Long userId, Comment body) {
        if (body.getMomentId() == null) {
            throw new ServiceException("缺少动态 ID");
        }
        Moment m = momentMapper.selectById(body.getMomentId());
        if (m == null || m.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        String content = body.getContent() == null ? "" : body.getContent().trim();
        if (content.isEmpty()) {
            throw new ServiceException("评论内容不能为空");
        }
        if (content.length() > 500) {
            throw new ServiceException("评论最多500字");
        }
        body.setContent(content);
        if (body.getParentId() != null && body.getParentId() <= 0) {
            body.setParentId(null);
        }
        if (body.getReplyToUserId() != null && body.getReplyToUserId() <= 0) {
            body.setReplyToUserId(null);
        }
        body.setUserId(userId);
        body.setCreatedAt(DateUtil.date());
        if (body.getParentId() != null && body.getParentId() > 0) {
            Comment parent = commentMapper.selectById(body.getParentId());
            if (parent == null) {
                throw new ServiceException("父评论不存在");
            }
            if (!Objects.equals(parent.getMomentId(), body.getMomentId())) {
                throw new ServiceException("父评论不属于该动态");
            }
            if (body.getReplyToUserId() == null) {
                body.setReplyToUserId(parent.getUserId());
            }
        } else {
            body.setParentId(null);
            body.setReplyToUserId(null);
        }
        commentMapper.insert(body);
        momentMapper.update(null, Wrappers.<Moment>lambdaUpdate()
            .setSql("comment_count = comment_count + 1")
            .eq(Moment::getId, body.getMomentId()));
        return body.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, Long commentId) {
        if (commentId == null || commentId <= 0) {
            throw new ServiceException("评论无效");
        }
        Comment c = commentMapper.selectById(commentId);
        if (c == null) {
            throw new ServiceException("评论不存在");
        }
        if (!c.getUserId().equals(userId)) {
            throw new ServiceException("无权删除该评论");
        }
        long replies = commentMapper.selectCount(Wrappers.<Comment>lambdaQuery()
            .eq(Comment::getParentId, commentId));
        if (replies > 0) {
            throw new ServiceException("请先删除子回复");
        }
        commentMapper.deleteById(commentId);
        momentMapper.update(null, Wrappers.<Moment>lambdaUpdate()
            .setSql("comment_count = GREATEST(0, comment_count - 1)")
            .eq(Moment::getId, c.getMomentId()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Comment> listByMoment(Long momentId) {
        return commentMapper.selectList(Wrappers.<Comment>lambdaQuery()
            .eq(Comment::getMomentId, momentId)
            .orderByAsc(Comment::getCreatedAt));
    }
}

package com.ygm.social.service;

import com.ygm.social.domain.Comment;

import java.util.List;

/**
 * 动态评论：平铺列表 + 树形由 {@code parent_id} 表达。
 */
public interface ICommentService {

    /**
     * 发表评论；根评论 {@code parentId} 为空。
     */
    Long add(Long userId, Comment body);

    /**
     * 某动态下全部评论，按创建时间升序。
     */
    List<Comment> listByMoment(Long momentId);

    /**
     * 删除本人评论；存在子回复时不允许删除。
     */
    void remove(Long userId, Long commentId);
}

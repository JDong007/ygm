package com.ygm.social.service;

import com.ygm.social.domain.YgmComment;

import java.util.List;

/**
 * 动态评论：平铺列表 + 树形由 {@code parent_id} 表达。
 */
public interface IYgmCommentService {

    /**
     * 发表评论；根评论 {@code parentId} 为空。
     */
    Long add(Long userId, YgmComment body);

    /**
     * 某动态下全部评论，按创建时间升序。
     */
    List<YgmComment> listByMoment(Long momentId);
}

package com.ygm.social.service;

import java.util.Collection;
import java.util.Set;

/**
 * 点赞 / 取消点赞；与 {@code ygm_like} 唯一键配合实现幂等。
 */
public interface ILikeService {

    /**
     * 点赞；已点过则直接成功（幂等）。
     */
    void like(Long userId, int targetType, Long targetId);

    /**
     * 取消点赞；未点过则直接成功（幂等）。
     */
    void unlike(Long userId, int targetType, Long targetId);

    /**
     * 是否已点赞指定目标。
     */
    boolean hasLiked(Long userId, int targetType, Long targetId);

    /**
     * 当前用户对一批动态中已点赞的动态 id 集合（仅 {@code targetType=1} 动态）。
     */
    Set<Long> listLikedMomentIds(Long userId, Collection<Long> momentIds);
}

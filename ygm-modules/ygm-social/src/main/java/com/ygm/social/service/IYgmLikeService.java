package com.ygm.social.service;

/**
 * 点赞 / 取消点赞；与 {@code ygm_like} 唯一键配合实现幂等。
 */
public interface IYgmLikeService {

    /**
     * 点赞；已点过则直接成功（幂等）。
     */
    void like(Long userId, int targetType, Long targetId);

    /**
     * 取消点赞；未点过则直接成功（幂等）。
     */
    void unlike(Long userId, int targetType, Long targetId);
}

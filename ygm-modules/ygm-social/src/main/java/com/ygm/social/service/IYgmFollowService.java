package com.ygm.social.service;

/**
 * 关注 / 取关；依赖 {@code ygm_follow} 唯一键幂等。
 */
public interface IYgmFollowService {

    /**
     * 关注目标用户或猫咪档案。
     */
    void follow(Long userId, int followType, Long targetId);

    /**
     * 取消关注。
     */
    void unfollow(Long userId, int followType, Long targetId);
}

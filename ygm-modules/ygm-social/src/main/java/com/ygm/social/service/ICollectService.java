package com.ygm.social.service;

import java.util.Collection;
import java.util.Set;

/**
 * 动态收藏：关系表 {@code ygm_moment_collect} 与 {@code ygm_moment.collect_count}。
 */
public interface ICollectService {

    /**
     * 收藏动态（幂等）。
     */
    void collect(Long userId, Long momentId);

    /**
     * 取消收藏（幂等）。
     */
    void uncollect(Long userId, Long momentId);

    /**
     * 当前用户对一批动态中已收藏的 id 集合。
     */
    Set<Long> listCollectedMomentIds(Long userId, Collection<Long> momentIds);
}

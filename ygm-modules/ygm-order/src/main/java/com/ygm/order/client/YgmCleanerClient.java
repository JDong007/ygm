package com.ygm.order.client;

/**
 * 订单域调用喵洁士域校验（后续可替换为 Dubbo / HTTP）
 */
public interface YgmCleanerClient {

    /**
     * 判断该喵洁士 profile 当前是否处于「可接单」等业务允许状态（具体规则由实现决定）。
     *
     * @param cleanerProfileId {@code ygm_cleaner_profile.id}
     * @return {@code true} 表示允许接单校验通过
     */
    boolean isCleanerAcceptingOrders(Long cleanerProfileId);
}

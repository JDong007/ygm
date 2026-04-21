package com.ygm.mall.api;

/**
 * 团购截止时间后下架处理：由 {@code ygm-job} SnailJob 触发，{@code ygm-mall} 实现。
 */
public interface RemoteMallGroupBuyJobService {

    /**
     * 将已过 {@code group_buy_end_at} 且仍为团购上架态的商品下架。
     *
     * @return 更新行数
     */
    int expireEndedGroupBuys();
}

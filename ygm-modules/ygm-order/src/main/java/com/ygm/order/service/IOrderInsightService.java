package com.ygm.order.service;

import com.ygm.order.domain.vo.ServiceInsightVo;

public interface IOrderInsightService {

    /**
     * 下单人查看喵星云摘要（无录像/处理中/失败/就绪降级说明见 {@link com.ygm.order.domain.vo.ServiceInsightVo}）。
     */
    ServiceInsightVo getServiceInsight(Long userId, Long orderId);
}

package com.ygm.order.service;

import com.ygm.order.domain.dto.OrderDisputeCreateRequest;
import com.ygm.order.domain.vo.OrderDisputeCurrentVo;

/**
 * 服务订单诉求
 */
public interface IOrderDisputeService {

    /**
     * 发起诉求（幂等：存在未结案诉求则拒绝重复发起）
     */
    Long createDispute(Long loginUserId, Long orderId, OrderDisputeCreateRequest body);

    /**
     * 当前进行中的诉求；无则返回 {@code null}
     */
    OrderDisputeCurrentVo getCurrentDisputeVo(Long loginUserId, Long orderId);
}

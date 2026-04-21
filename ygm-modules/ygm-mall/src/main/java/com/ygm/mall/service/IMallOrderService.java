package com.ygm.mall.service;

import com.ygm.mall.domain.dto.MallOrderCreateRequest;
import com.ygm.mall.domain.dto.MallPayPrepayRequest;
import com.ygm.mall.domain.vo.MallOrderLogisticsVo;
import com.ygm.mall.domain.vo.MallOrderVo;
import com.ygm.pay.api.dto.PayPrepayResult;

public interface IMallOrderService {

    Long submitOrder(Long userId, MallOrderCreateRequest body);

    PayPrepayResult prepay(Long userId, Long orderId, MallPayPrepayRequest body);

    MallOrderVo orderDetail(Long userId, Long orderId);

    MallOrderLogisticsVo logistics(Long userId, Long orderId);
}

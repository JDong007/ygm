package com.ygm.pay.api;

import java.math.BigDecimal;

/**
 * 商城订单支付回写：由 {@code ygm-mall} 实现；订单号须以 {@code MALL} 前缀与 {@code ygm_order} 区分。
 */
public interface RemoteMallOrderPayService {

    boolean confirmPaid(String orderNo, Integer payWay, String thirdPartyTradeNo,
                        BigDecimal paidAmount, String outTradeNo);
}

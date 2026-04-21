package com.ygm.pay.api;

import java.math.BigDecimal;

/**
 * 订单支付结果回写：由 {@code ygm-order} 实现，支付服务在验签成功后回调。
 */
public interface RemoteOrderPayService {

    /**
     * 将订单标记为已支付（幂等：已支付则返回 true）。
     *
     * @param orderNo           业务订单号 {@code ygm_order.order_no}
     * @param payWay            1 微信 2 支付宝（与库注释一致）
     * @param thirdPartyTradeNo 渠道交易号
     * @param paidAmount        实付金额（元）
     * @param outTradeNo        商户侧支付单号（与预下单一致）
     * @return 是否处理成功（含幂等命中）
     */
    boolean confirmPaid(String orderNo, Integer payWay, String thirdPartyTradeNo,
                        BigDecimal paidAmount, String outTradeNo);
}

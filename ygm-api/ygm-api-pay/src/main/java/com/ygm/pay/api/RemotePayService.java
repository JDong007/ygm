package com.ygm.pay.api;

import com.ygm.pay.api.dto.PayPrepayRequest;
import com.ygm.pay.api.dto.PayPrepayResult;

/**
 * 支付域对外能力：由 {@code ygm-pay} 实现，订单服务发起预下单。
 */
public interface RemotePayService {

    /**
     * 生成第三方支付调起参数（支付宝 orderStr / 微信调起支付字段）。
     */
    PayPrepayResult prepay(PayPrepayRequest request);
}

package com.ygm.pay.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 预下单入参（订单域已校验用户与金额后传入）。
 */
@Data
public class PayPrepayRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long orderId;
    private Long userId;
    private String orderNo;
    private BigDecimal payAmount;
    /** 1 微信 2 支付宝 */
    private Integer payWay;
    /** 微信 JSAPI 必填 */
    private String wxOpenid;
    /** 商品说明 */
    private String subject;
}

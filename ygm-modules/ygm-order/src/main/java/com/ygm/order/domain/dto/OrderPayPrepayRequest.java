package com.ygm.order.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发起预下单：1 微信 JSAPI，2 支付宝 App。
 */
@Data
public class OrderPayPrepayRequest {

    @NotNull(message = "支付方式不能为空")
    private Integer payWay;

    /** 微信 JSAPI 必填 */
    private String wxOpenid;
}

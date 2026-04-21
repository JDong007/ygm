package com.ygm.pay.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 预下单结果：支付宝返回一条 orderStr；微信返回调起支付字段 Map。
 */
@Data
public class PayPrepayResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 1 微信 2 支付宝 */
    private Integer payWay;
    /** 支付宝 sdkExecute 返回体，客户端直接调起 */
    private String alipayOrderStr;
    /** 微信：appId、timeStamp、nonceStr、package、signType、paySign */
    private Map<String, String> wechatPayParams = new LinkedHashMap<>();
    /** 本次商户支付单号（与渠道 out_trade_no 一致） */
    private String outTradeNo;
}

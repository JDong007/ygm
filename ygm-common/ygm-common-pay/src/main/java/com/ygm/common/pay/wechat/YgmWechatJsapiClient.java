package com.ygm.common.pay.wechat;

import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;

/**
 * 微信小程序 JSAPI：基于官方 {@link JsapiServiceExtension#prepayWithRequestPayment}。
 */
public class YgmWechatJsapiClient {

    private final JsapiServiceExtension extension;
    private final String appId;
    private final String mchId;

    public YgmWechatJsapiClient(Config config, String appId, String mchId) {
        this.extension = new JsapiServiceExtension.Builder().config(config).build();
        this.appId = appId;
        this.mchId = mchId;
    }

    /**
     * 下单并返回调起支付参数（含 paySign 等）。
     *
     * @param totalFen 金额分
     */
    public PrepayWithRequestPaymentResponse prepayWithRequestPayment(String outTradeNo, String description,
                                                                       int totalFen, String notifyUrl,
                                                                       String openid) {
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setCurrency("CNY");
        amount.setTotal(totalFen);
        request.setAmount(amount);
        request.setAppid(appId);
        request.setMchid(mchId);
        request.setDescription(description);
        request.setNotifyUrl(notifyUrl);
        request.setOutTradeNo(outTradeNo);
        Payer payer = new Payer();
        payer.setOpenid(openid);
        request.setPayer(payer);
        return extension.prepayWithRequestPayment(request);
    }
}

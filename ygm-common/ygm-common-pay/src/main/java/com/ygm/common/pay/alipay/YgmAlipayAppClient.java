package com.ygm.common.pay.alipay;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * 支付宝 App 支付：基于官方 {@link DefaultAlipayClient} 与 {@link AlipayTradeAppPayRequest}。
 */
@Slf4j
public class YgmAlipayAppClient {

    private final AlipayClient alipayClient;

    public YgmAlipayAppClient(String serverUrl, String appId, String appPrivateKey, String alipayPublicKey) {
        this.alipayClient = new DefaultAlipayClient(serverUrl, appId, appPrivateKey, "json", "UTF-8",
            alipayPublicKey, "RSA2");
    }

    /**
     * 生成客户端调起支付所需的 orderStr（sdkExecute 返回体）。
     */
    public String appPay(String outTradeNo, String subject, String totalAmount, String notifyUrl) {
        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
        request.setNotifyUrl(notifyUrl);
        String biz = "{\"out_trade_no\":\"" + escapeJson(outTradeNo) + "\",\"total_amount\":\"" + totalAmount
            + "\",\"subject\":\"" + escapeJson(subject) + "\",\"product_code\":\"QUICK_MSECURITY_PAY\"}";
        request.setBizContent(biz);
        try {
            AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
            if (!response.isSuccess()) {
                log.warn("alipay app pay sdkExecute failed body={}", response.getBody());
                throw new IllegalStateException("支付宝下单失败");
            }
            return response.getBody();
        } catch (AlipayApiException e) {
            throw new IllegalStateException("支付宝 SDK 调用异常", e);
        }
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

package com.ygm.pay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 支付宝 / 微信商户参数（由 Nacos 注入，勿提交生产密钥）。
 */
@Data
@ConfigurationProperties(prefix = "ygm.pay")
public class YgmPayProperties {

    /** 网关公网可访问：支付宝异步通知地址 */
    private String alipayNotifyUrl = "";
    /** 网关公网可访问：微信异步通知地址 */
    private String wechatNotifyUrl = "";

    private final Alipay alipay = new Alipay();
    private final Wechat wechat = new Wechat();

    @Data
    public static class Alipay {
        private String serverUrl = "https://openapi.alipay.com/gateway.do";
        private String appId = "";
        private String privateKey = "";
        private String alipayPublicKey = "";
    }

    @Data
    public static class Wechat {
        /** 为 true 时注册微信 Config Bean（启动会拉证书） */
        private boolean enabled = false;
        private String mchId = "";
        private String mchSerialNo = "";
        private String apiV3Key = "";
        private String appId = "";
        /** apiclient_key.pem 本地路径（与 privateKeyPem 二选一） */
        private String privateKeyPath = "";
        /** PEM 文本（与 privateKeyPath 二选一） */
        private String privateKeyPem = "";
    }
}

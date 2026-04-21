package com.ygm.pay.config;

import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * 微信支付 Config（构造时会拉取平台证书，建议单例）。
 */
@Configuration
@EnableConfigurationProperties(YgmPayProperties.class)
public class YgmPayBeans {

    @Bean
    @ConditionalOnProperty(prefix = "ygm.pay.wechat", name = "enabled", havingValue = "true")
    public Config wechatPayConfig(YgmPayProperties props) {
        YgmPayProperties.Wechat w = props.getWechat();
        if (!StringUtils.hasText(w.getMchId()) || !StringUtils.hasText(w.getApiV3Key())) {
            throw new IllegalStateException("ygm.pay.wechat 商户号或 apiV3Key 未配置");
        }
        RSAAutoCertificateConfig.Builder b = new RSAAutoCertificateConfig.Builder()
            .merchantId(w.getMchId())
            .merchantSerialNumber(w.getMchSerialNo())
            .apiV3Key(w.getApiV3Key());
        if (StringUtils.hasText(w.getPrivateKeyPath())) {
            b.privateKeyFromPath(w.getPrivateKeyPath());
        } else if (StringUtils.hasText(w.getPrivateKeyPem())) {
            b.privateKey(w.getPrivateKeyPem());
        } else {
            throw new IllegalStateException("ygm.pay.wechat.privateKeyPath 或 privateKeyPem 未配置");
        }
        return b.build();
    }
}

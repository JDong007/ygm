package com.ygm.pay.dubbo;

import cn.hutool.core.util.RandomUtil;
import com.ygm.common.core.exception.ServiceException;
import cn.hutool.core.util.StrUtil;
import com.ygm.common.pay.alipay.YgmAlipayAppClient;
import com.ygm.common.pay.wechat.YgmWechatJsapiClient;
import com.ygm.pay.api.RemotePayService;
import com.ygm.pay.api.dto.PayPrepayRequest;
import com.ygm.pay.api.dto.PayPrepayResult;
import com.ygm.pay.config.YgmPayProperties;
import com.ygm.pay.domain.PayRecord;
import com.ygm.pay.mapper.PayRecordMapper;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 预下单：落 {@code ygm_pay_record} 并调官方 SDK。
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class RemotePayServiceImpl implements RemotePayService {

    private final YgmPayProperties props;
    private final PayRecordMapper payRecordMapper;
    private final ObjectProvider<Config> wechatConfig;

    @Override
    public PayPrepayResult prepay(PayPrepayRequest request) {
        if (request == null || request.getOrderId() == null || StrUtil.isBlank(request.getOrderNo())) {
            throw new ServiceException("预下单参数不完整");
        }
        if (request.getPayWay() == null || (request.getPayWay() != 1 && request.getPayWay() != 2)) {
            throw new ServiceException("支付方式须为 1 微信或 2 支付宝");
        }
        if (request.getPayAmount() == null || request.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("支付金额须大于 0");
        }

        String outTradeNo = buildOutTradeNo(request.getOrderId());

        PayRecord record = new PayRecord();
        record.setOrderId(request.getOrderId());
        record.setOrderNo(request.getOrderNo());
        record.setOutTradeNo(outTradeNo);
        record.setPayChannel(request.getPayWay());
        record.setAmount(request.getPayAmount());
        record.setStatus(0);
        record.setCreatedAt(new Date());
        record.setUpdatedAt(new Date());
        payRecordMapper.insert(record);

        String subject = StrUtil.isNotBlank(request.getSubject()) ? request.getSubject() : "约个喵服务订单";

        PayPrepayResult result = new PayPrepayResult();
        result.setPayWay(request.getPayWay());
        result.setOutTradeNo(outTradeNo);

        if (request.getPayWay() == 2) {
            YgmPayProperties.Alipay a = props.getAlipay();
            if (StrUtil.isBlank(a.getAppId()) || StrUtil.isBlank(a.getPrivateKey())) {
                throw new ServiceException("支付宝渠道未配置");
            }
            if (StrUtil.isBlank(props.getAlipayNotifyUrl())) {
                throw new ServiceException("支付宝异步通知地址未配置");
            }
            YgmAlipayAppClient client = new YgmAlipayAppClient(a.getServerUrl(), a.getAppId(), a.getPrivateKey(),
                a.getAlipayPublicKey());
            String total = request.getPayAmount().setScale(2, RoundingMode.HALF_UP).toPlainString();
            String orderStr = client.appPay(outTradeNo, subject, total, props.getAlipayNotifyUrl());
            result.setAlipayOrderStr(orderStr);
            return result;
        }

        Config wx = wechatConfig.getIfAvailable();
        if (wx == null) {
            throw new ServiceException("微信支付渠道未配置");
        }
        if (StrUtil.isBlank(props.getWechatNotifyUrl())) {
            throw new ServiceException("微信异步通知地址未配置");
        }
        if (StrUtil.isBlank(request.getWxOpenid())) {
            throw new ServiceException("微信小程序支付需要 openid");
        }
        YgmPayProperties.Wechat w = props.getWechat();
        YgmWechatJsapiClient jsapi = new YgmWechatJsapiClient(wx, w.getAppId(), w.getMchId());
        int fen = request.getPayAmount().multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValue();
        PrepayWithRequestPaymentResponse r = jsapi.prepayWithRequestPayment(outTradeNo, subject, fen,
            props.getWechatNotifyUrl(), request.getWxOpenid());
        result.setWechatPayParams(toWxMap(r));
        return result;
    }

    private static String buildOutTradeNo(Long orderId) {
        return orderId + "_" + RandomUtil.randomNumbers(10);
    }

    private static Map<String, String> toWxMap(PrepayWithRequestPaymentResponse r) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("appId", r.getAppId());
        m.put("timeStamp", r.getTimeStamp());
        m.put("nonceStr", r.getNonceStr());
        m.put("package", r.getPackageVal());
        m.put("signType", r.getSignType());
        m.put("paySign", r.getPaySign());
        return m;
    }
}

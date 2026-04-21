package com.ygm.pay.service;

import cn.hutool.core.io.IoUtil;
import com.alipay.api.internal.util.AlipaySignature;
import com.ygm.pay.api.RemoteMallOrderPayService;
import com.ygm.pay.api.RemoteOrderPayService;
import com.ygm.pay.config.YgmPayProperties;
import com.ygm.pay.domain.PayRecord;
import com.ygm.pay.mapper.PayRecordMapper;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.exception.ValidationException;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 渠道异步通知：验签后回写订单。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayNotifyService {

    private final YgmPayProperties props;
    private final PayRecordMapper payRecordMapper;
    private final ObjectProvider<Config> wechatConfig;

    @DubboReference(timeout = 10000, retries = 0)
    private RemoteOrderPayService remoteOrderPayService;

    @DubboReference(timeout = 10000, retries = 0, check = false)
    private RemoteMallOrderPayService remoteMallOrderPayService;

    /**
     * @return 支付宝要求 success / failure 纯文本
     */
    public String handleAlipay(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v.length > 0) {
                params.put(k, v[0]);
            }
        });
        try {
            if (!AlipaySignature.rsaCheckV1(params, props.getAlipay().getAlipayPublicKey(), "UTF-8", "RSA2")) {
                log.warn("支付宝异步通知验签失败");
                return "failure";
            }
        } catch (Exception e) {
            log.error("支付宝验签异常", e);
            return "failure";
        }
        if (!"TRADE_SUCCESS".equals(params.get("trade_status"))) {
            return "success";
        }
        String outTradeNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        BigDecimal amount = new BigDecimal(params.get("total_amount"));
        return finishChannel(2, outTradeNo, tradeNo, amount) ? "success" : "failure";
    }

    /**
     * 微信支付回调：HTTP 200 + JSON
     */
    public ResponseEntity<String> handleWechat(HttpServletRequest request) throws IOException {
        Config config = wechatConfig.getIfAvailable();
        if (config == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("");
        }
        String body = IoUtil.read(request.getInputStream(), StandardCharsets.UTF_8);
        RequestParam param = new RequestParam.Builder()
            .serialNumber(request.getHeader("Wechatpay-Serial"))
            .nonce(request.getHeader("Wechatpay-Nonce"))
            .signature(request.getHeader("Wechatpay-Signature"))
            .timestamp(request.getHeader("Wechatpay-Timestamp"))
            .body(body)
            .build();
        NotificationParser parser = new NotificationParser((NotificationConfig) config);
        Transaction tx;
        try {
            tx = parser.parse(param, Transaction.class);
        } catch (ValidationException e) {
            log.warn("微信异步通知验签失败", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("");
        }
        if (tx.getTradeState() != Transaction.TradeStateEnum.SUCCESS) {
            return ResponseEntity.ok("{\"code\":\"SUCCESS\",\"message\":\"成功\"}");
        }
        if (tx.getAmount() == null || tx.getAmount().getTotal() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("");
        }
        BigDecimal yuan = BigDecimal.valueOf(tx.getAmount().getTotal())
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        boolean ok = finishChannel(1, tx.getOutTradeNo(), tx.getTransactionId(), yuan);
        if (!ok) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("");
        }
        return ResponseEntity.ok("{\"code\":\"SUCCESS\",\"message\":\"成功\"}");
    }

    private boolean finishChannel(int payWay, String outTradeNo, String thirdPartyNo, BigDecimal amount) {
        PayRecord pr = payRecordMapper.selectByOutTradeNo(outTradeNo);
        if (pr == null) {
            log.warn("未找到支付流水 outTradeNo={}", outTradeNo);
            return false;
        }
        if (pr.getStatus() != null && pr.getStatus() == 1) {
            return true;
        }
        boolean ok;
        String orderNo = pr.getOrderNo();
        if (orderNo != null && orderNo.startsWith("MALL")) {
            ok = remoteMallOrderPayService.confirmPaid(orderNo, payWay, thirdPartyNo, amount, outTradeNo);
        } else {
            ok = remoteOrderPayService.confirmPaid(orderNo, payWay, thirdPartyNo, amount, outTradeNo);
        }
        if (!ok) {
            return false;
        }
        pr.setStatus(1);
        pr.setThirdTradeNo(thirdPartyNo);
        pr.setUpdatedAt(new Date());
        payRecordMapper.updateById(pr);
        return true;
    }
}

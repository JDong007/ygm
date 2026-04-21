package com.ygm.pay.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.ygm.pay.service.PayNotifyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 第三方支付异步通知（公网回调，无登录态）。
 */
@RestController
@RequestMapping("/notify")
@RequiredArgsConstructor
public class PayNotifyController {

    private final PayNotifyService payNotifyService;

    @SaIgnore
    @PostMapping(value = "/alipay", produces = MediaType.TEXT_PLAIN_VALUE)
    public String alipay(HttpServletRequest request) {
        return payNotifyService.handleAlipay(request);
    }

    @SaIgnore
    @PostMapping(value = "/wechat", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> wechat(HttpServletRequest request) throws IOException {
        return payNotifyService.handleWechat(request);
    }
}

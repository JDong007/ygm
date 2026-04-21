package com.ygm.mall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.mall.domain.dto.MallOrderCreateRequest;
import com.ygm.mall.domain.dto.MallPayPrepayRequest;
import com.ygm.mall.domain.vo.MallOrderLogisticsVo;
import com.ygm.mall.domain.vo.MallOrderVo;
import com.ygm.mall.service.IMallOrderService;
import com.ygm.pay.api.dto.PayPrepayResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
public class MallOrderController extends BaseController {

    private final IMallOrderService mallOrderService;

    @SaCheckLogin
    @PostMapping("/orders")
    public R<Long> create(@Valid @RequestBody MallOrderCreateRequest body) {
        return R.ok(mallOrderService.submitOrder(LoginHelper.getUserId(), body));
    }

    @SaCheckLogin
    @PostMapping("/orders/{id}/pay/prepay")
    public R<PayPrepayResult> prepay(@PathVariable Long id, @Valid @RequestBody MallPayPrepayRequest body) {
        return R.ok(mallOrderService.prepay(LoginHelper.getUserId(), id, body));
    }

    @SaCheckLogin
    @GetMapping("/orders/{id}")
    public R<MallOrderVo> detail(@PathVariable Long id) {
        return R.ok(mallOrderService.orderDetail(LoginHelper.getUserId(), id));
    }

    @SaCheckLogin
    @GetMapping("/orders/{id}/logistics")
    public R<MallOrderLogisticsVo> logistics(@PathVariable Long id) {
        return R.ok(mallOrderService.logistics(LoginHelper.getUserId(), id));
    }
}

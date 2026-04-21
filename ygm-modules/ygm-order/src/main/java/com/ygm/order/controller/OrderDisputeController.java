package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.order.domain.dto.OrderDisputeCreateRequest;
import com.ygm.order.domain.vo.OrderDisputeCurrentVo;
import com.ygm.order.service.IOrderDisputeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务订单诉求（网关经 /order 转发后，服务侧路径与 {@code OrderController} 一致，无前缀 {@code /orders}）。
 * 全部接口需登录；网关未将 {@code /order/**} 列入匿名白名单。
 */
@Validated
@RestController
@RequiredArgsConstructor
public class OrderDisputeController extends BaseController {

    private final IOrderDisputeService orderDisputeService;

    /**
     * 发起诉求：POST /order/{id}/disputes（网关完整路径）
     */
    @SaCheckLogin
    @PostMapping("/{id}/disputes")
    public R<Long> create(@PathVariable Long id, @Valid @RequestBody OrderDisputeCreateRequest body) {
        return R.ok(orderDisputeService.createDispute(LoginHelper.getUserId(), id, body));
    }

    /**
     * 当前诉求：GET /order/{id}/disputes/current
     */
    @SaCheckLogin
    @GetMapping("/{id}/disputes/current")
    public R<OrderDisputeCurrentVo> current(@PathVariable Long id) {
        return R.ok(orderDisputeService.getCurrentDisputeVo(LoginHelper.getUserId(), id));
    }
}

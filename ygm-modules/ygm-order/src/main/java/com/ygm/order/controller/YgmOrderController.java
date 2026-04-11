package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.order.domain.YgmOrder;
import com.ygm.order.domain.dto.YgmOrderAcceptRequest;
import com.ygm.order.domain.dto.YgmOrderCreateRequest;
import com.ygm.order.domain.vo.CleanerBriefVo;
import com.ygm.order.service.IYgmOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端订单 API；细粒度权限字见 {@link com.ygm.order.constants.AppApiPermissions}，可按需在方法上加 {@code @SaCheckPermission}。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class YgmOrderController extends BaseController {

    private final IYgmOrderService orderService;

    /**
     * 创建订单；需登录，用户 ID 来自 Sa-Token。
     *
     * @param body 下单请求体
     * @return 新订单主键
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> create(@Valid @RequestBody YgmOrderCreateRequest body) {
        return R.ok(orderService.submitOrder(LoginHelper.getUserId(), body));
    }

    /**
     * 订单详情；下单人或已接单喵洁士可见。
     *
     * @param id 订单主键
     */
    @SaCheckLogin
    @GetMapping("/{id}")
    public R<YgmOrder> detail(@PathVariable Long id) {
        return R.ok(orderService.getOrder(LoginHelper.getUserId(), id));
    }

    /**
     * 待分配订单下，查询可接单喵洁士列表（仅订单 owner）。
     *
     * @param id   订单主键
     * @param city 可选，服务城市
     */
    @SaCheckLogin
    @GetMapping("/{id}/available-cleaners")
    public R<List<CleanerBriefVo>> availableCleaners(@PathVariable Long id,
                                                     @RequestParam(required = false) String city) {
        return R.ok(orderService.listAvailableCleaners(LoginHelper.getUserId(), id, city));
    }

    /**
     * 喵洁士接单。
     *
     * @param id   订单主键
     * @param body 含喵洁士 profile 主键
     */
    @SaCheckLogin
    @PostMapping("/{id}/accept")
    public R<Void> accept(@PathVariable Long id, @Valid @RequestBody YgmOrderAcceptRequest body) {
        orderService.acceptOrder(LoginHelper.getUserId(), id, body);
        return R.ok();
    }

    /**
     * 用户确认订单完成。
     *
     * @param id 订单主键
     */
    @SaCheckLogin
    @PostMapping("/{id}/complete")
    public R<Void> complete(@PathVariable Long id) {
        orderService.completeOrder(LoginHelper.getUserId(), id);
        return R.ok();
    }
}

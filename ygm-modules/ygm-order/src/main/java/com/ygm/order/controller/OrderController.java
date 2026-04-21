package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.order.domain.dto.OrderAcceptRequest;
import com.ygm.order.domain.dto.OrderAvailableCleanersRequest;
import com.ygm.order.domain.dto.OrderCreateRequest;
import com.ygm.order.domain.dto.OrderPayPrepayRequest;
import com.ygm.order.domain.dto.OrderSubmitAssignedRequest;
import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import com.ygm.pay.api.dto.PayPrepayResult;
import com.ygm.order.domain.vo.OrderVo;
import com.ygm.order.domain.vo.ServiceInsightVo;
import com.ygm.order.service.IOrderInsightService;
import com.ygm.order.service.IOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端订单 API；细粒度权限字见 {@link com.ygm.order.constants.AppApiPermissions}，可按需在方法上加 {@code @SaCheckPermission}。
 */
@Validated
@RestController
@RequiredArgsConstructor
public class OrderController extends BaseController {

    private final IOrderService orderService;
    private final IOrderInsightService orderInsightService;

    /**
     * 创建订单；需登录，用户 ID 来自 Sa-Token。
     *
     * @param body 下单请求体
     * @return 新订单主键
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> create(@Valid @RequestBody OrderCreateRequest body) {
        return R.ok(orderService.submitOrder(LoginHelper.getUserId(), body));
    }

    /**
     * 不创建订单，按表单参数计算可选喵洁士列表。
     */
    @SaCheckLogin
    @PostMapping("/available/cleaners")
    public R<List<CleanerBriefVo>> availableCleanersByRequest(@Valid @RequestBody OrderAvailableCleanersRequest body) {
        return R.ok(orderService.listAvailableCleanersByRequest(LoginHelper.getUserId(), body));
    }

    /**
     * 先选喵洁士，再创建并直接分配订单（进入待服务）。
     *
     * @return 新订单主键
     */
    @SaCheckLogin
    @PostMapping("/submit/assigned")
    public R<Long> submitAssigned(@Valid @RequestBody OrderSubmitAssignedRequest body) {
        return R.ok(orderService.submitOrderAssigned(LoginHelper.getUserId(), body));
    }

    /**
     * 当前登录用户（下单人）的订单列表。
     */
    @SaCheckLogin
    @GetMapping("/mine")
    public R<List<OrderVo>> mine() {
        return R.ok(orderService.listMyOrdersAsOwner(LoginHelper.getUserId()));
    }

    /**
     * 订单详情；下单人或已接单喵洁士可见。
     *
     * @param id 订单主键
     */
    @SaCheckLogin
    @GetMapping("/{id}")
    public R<OrderVo> detail(@PathVariable Long id) {
        return R.ok(orderService.getOrderDetailVo(LoginHelper.getUserId(), id));
    }

    /**
     * 喵星云服务摘要：依赖 {@code ygm_order_video} 与 {@code ygm_ai_report}。
     */
    @SaCheckLogin
    @GetMapping("/{id}/service-insight")
    public R<ServiceInsightVo> serviceInsight(@PathVariable Long id) {
        return R.ok(orderInsightService.getServiceInsight(LoginHelper.getUserId(), id));
    }

    /**
     * 待分配订单下，查询可接单喵洁士列表（仅订单 owner）。
     *
     * @param id   订单主键
     * @param city 可选，服务城市
     */
    @SaCheckLogin
    @GetMapping("/{id}/available/cleaners")
    public R<List<CleanerBriefVo>> availableCleaners(@PathVariable Long id,
                                                     @RequestParam(required = false) String city) {
        return R.ok(orderService.listAvailableCleaners(LoginHelper.getUserId(), id, city));
    }

    /**
     * 待分配订单下查看某位候选喵洁士详情（预约第三步）。
     */
    @SaCheckLogin
    @GetMapping("/{id}/available-cleaners/{cleanerProfileId}")
    public R<CleanerDetailVo> availableCleanerDetail(@PathVariable Long id,
                                                     @PathVariable Long cleanerProfileId) {
        return R.ok(orderService.getAvailableCleanerDetail(LoginHelper.getUserId(), id, cleanerProfileId));
    }

    /**
     * 预下单：返回支付宝 orderStr 或微信调起支付参数。
     */
    @SaCheckLogin
    @PostMapping("/{id}/pay/prepay")
    public R<PayPrepayResult> prepay(@PathVariable Long id, @Valid @RequestBody OrderPayPrepayRequest body) {
        return R.ok(orderService.prepayOrder(LoginHelper.getUserId(), id, body));
    }

    /**
     * 喵洁士接单。
     *
     * @param id   订单主键
     * @param body 含喵洁士 profile 主键
     */
    @SaCheckLogin
    @PostMapping("/{id}/accept")
    public R<Void> accept(@PathVariable Long id, @Valid @RequestBody OrderAcceptRequest body) {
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

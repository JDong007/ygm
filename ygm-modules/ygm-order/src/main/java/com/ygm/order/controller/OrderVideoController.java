package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.order.domain.OrderVideo;
import com.ygm.order.domain.bo.OrderVideoBo;
import com.ygm.order.service.IOrderService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 订单服务录像元数据登记（URL、时长等）。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/{orderId}/videos")
public class OrderVideoController extends BaseController {

    private final IOrderService orderService;

    /**
     * 登记一条录像记录。
     *
     * @param orderId 订单主键
     * @param body    录像信息
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> register(@PathVariable Long orderId, @RequestBody OrderVideoBo body) {
        orderService.appendVideo(LoginHelper.getUserId(), orderId, MapstructUtils.convert(body, OrderVideo.class));
        return R.ok();
    }
}

package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.order.domain.YgmOrderVideo;
import com.ygm.order.service.IYgmOrderService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 订单服务录像元数据登记（URL、时长等）。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orders/{orderId}/videos")
public class YgmOrderVideoController extends BaseController {

    private final IYgmOrderService orderService;

    /**
     * 登记一条录像记录。
     *
     * @param orderId 订单主键
     * @param body    录像信息
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> register(@PathVariable Long orderId, @RequestBody YgmOrderVideo body) {
        orderService.appendVideo(LoginHelper.getUserId(), orderId, body);
        return R.ok();
    }
}

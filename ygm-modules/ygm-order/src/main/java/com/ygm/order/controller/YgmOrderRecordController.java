package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.order.domain.YgmOrderRecord;
import com.ygm.order.service.IYgmOrderService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 订单服务过程记录（文字/定位等）写入接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/orders/{orderId}/records")
public class YgmOrderRecordController extends BaseController {

    private final IYgmOrderService orderService;

    /**
     * 追加一条服务记录；参与方可写。
     *
     * @param orderId 订单主键
     * @param body    记录内容
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@PathVariable Long orderId, @RequestBody YgmOrderRecord body) {
        orderService.appendRecord(LoginHelper.getUserId(), orderId, body);
        return R.ok();
    }
}

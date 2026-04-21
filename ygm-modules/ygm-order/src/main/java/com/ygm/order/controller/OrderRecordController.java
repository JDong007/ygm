package com.ygm.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.order.domain.bo.OrderRecordBo;
import com.ygm.order.domain.OrderRecord;
import com.ygm.order.service.IOrderService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 订单服务过程记录（文字/定位等）写入接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/{orderId}/records")
public class OrderRecordController extends BaseController {

    private final IOrderService orderService;

    /**
     * 追加一条服务记录；参与方可写。
     *
     * @param orderId 订单主键
     * @param body    记录内容
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@PathVariable Long orderId, @RequestBody OrderRecordBo body) {
        orderService.appendRecord(LoginHelper.getUserId(), orderId, MapstructUtils.convert(body, OrderRecord.class));
        return R.ok();
    }
}

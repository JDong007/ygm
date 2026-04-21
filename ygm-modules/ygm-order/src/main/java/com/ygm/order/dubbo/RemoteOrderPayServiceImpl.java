package com.ygm.order.dubbo;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.order.domain.Order;
import com.ygm.order.mapper.OrderMapper;
import com.ygm.pay.api.RemoteOrderPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 支付成功回写 {@code ygm_order}（幂等）。
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class RemoteOrderPayServiceImpl implements RemoteOrderPayService {

    private final OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmPaid(String orderNo, Integer payWay, String thirdPartyTradeNo,
                               BigDecimal paidAmount, String outTradeNo) {
        Order o = orderMapper.selectOne(Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, orderNo));
        if (o == null) {
            log.warn("支付回调订单不存在 orderNo={}", orderNo);
            return false;
        }
        if (o.getPayStatus() != null && o.getPayStatus() == 1) {
            return true;
        }
        BigDecimal expect = o.getPayAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal actual = paidAmount.setScale(2, RoundingMode.HALF_UP);
        if (expect.compareTo(actual) != 0) {
            log.warn("支付金额不一致 orderNo={} expect={} actual={} outTradeNo={}", orderNo, expect, actual, outTradeNo);
            return false;
        }
        o.setPayWay(payWay);
        o.setPayTime(DateUtil.date());
        o.setPayStatus(1);
        o.setUpdatedAt(new Date());
        orderMapper.updateById(o);
        return true;
    }
}

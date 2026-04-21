package com.ygm.mall.dubbo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.mall.domain.MallOrder;
import com.ygm.mall.mapper.MallOrderMapper;
import com.ygm.pay.api.RemoteMallOrderPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 支付成功回写 {@code ygm_mall_order}（幂等）。
 */
@Slf4j
@Service
@DubboService
@RequiredArgsConstructor
public class RemoteMallOrderPayServiceImpl implements RemoteMallOrderPayService {

    private final MallOrderMapper mallOrderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmPaid(String orderNo, Integer payWay, String thirdPartyTradeNo,
                               BigDecimal paidAmount, String outTradeNo) {
        MallOrder o = mallOrderMapper.selectOne(Wrappers.<MallOrder>lambdaQuery().eq(MallOrder::getOrderNo, orderNo));
        if (o == null) {
            log.warn("商城支付回调订单不存在 orderNo={}", orderNo);
            return false;
        }
        if (o.getPayStatus() != null && o.getPayStatus() == 1) {
            return true;
        }
        BigDecimal expect = o.getTotalAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal actual = paidAmount.setScale(2, RoundingMode.HALF_UP);
        if (expect.compareTo(actual) != 0) {
            log.warn("商城支付金额不一致 orderNo={} expect={} actual={} outTradeNo={}", orderNo, expect, actual, outTradeNo);
            return false;
        }
        o.setPayStatus(1);
        o.setStatus(1);
        o.setUpdatedAt(new Date());
        mallOrderMapper.updateById(o);
        return true;
    }
}

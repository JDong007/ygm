package com.ygm.pay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ygm.pay.domain.PayRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 支付流水
 */
public interface PayRecordMapper extends BaseMapper<PayRecord> {

    PayRecord selectByOutTradeNo(@Param("outTradeNo") String outTradeNo);

    /**
     * 按业务订单号查询流水（新记录在后，供倒序展示时反转）。
     */
    List<PayRecord> selectByOrderNo(@Param("orderNo") String orderNo);
}

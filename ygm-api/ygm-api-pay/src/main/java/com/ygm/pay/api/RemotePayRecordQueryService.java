package com.ygm.pay.api;

import com.ygm.pay.api.dto.PayRecordBriefDto;

import java.util.List;

/**
 * 按业务订单号查询支付流水（用于订单诉求侧聚合展示等）。
 */
public interface RemotePayRecordQueryService {

    /**
     * 按订单号拉取流水，通常按主键倒序。
     *
     * @param orderNo {@code ygm_order.order_no}
     */
    List<PayRecordBriefDto> listByOrderNo(String orderNo);
}

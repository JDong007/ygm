package com.ygm.pay.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付流水摘要（供订单域展示支付/到账信息，非渠道原始报文）。
 */
@Data
public class PayRecordBriefDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String orderNo;
    /** 1 微信 2 支付宝 */
    private Integer payChannel;
    private BigDecimal amount;
    /** 0 待支付 1 成功 2 关闭 */
    private Integer status;
    private String thirdTradeNo;
    private Date updatedAt;
}

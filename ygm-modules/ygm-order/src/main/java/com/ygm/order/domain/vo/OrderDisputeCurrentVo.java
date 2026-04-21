package com.ygm.order.domain.vo;

import com.ygm.pay.api.dto.PayRecordBriefDto;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 当前订单诉求 + 支付流水摘要（渠道到账时效以下游为准，见文案提示）。
 */
@Data
public class OrderDisputeCurrentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orderId;
    private Integer status;
    private String title;
    private String description;
    private Integer disputeType;
    private String resolutionSummary;
    private BigDecimal refundAmount;
    private Integer refundStatus;
    private Date createdAt;
    private Date updatedAt;

    /** 与 {@link com.ygm.common.core.domain.R} 同级业务提示：退款到账可能滞后于状态更新 */
    private String refundTimingHint;

    private List<PayRecordBriefDto> payRecords;
}

package com.ygm.order.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户端创建订单请求 DTO，字段与 {@code ygm_order} 可写列对齐（不含系统自动字段）。
 */
@Data
public class YgmOrderCreateRequest {

    @NotNull
    private Integer orderType;
    @NotNull
    private Long addressId;
    private String catInfo;
    @NotNull
    private LocalDateTime serviceStartTime;
    @NotNull
    private LocalDateTime serviceEndTime;
    private Integer serviceDays;
    private String specialRequirements;
    @NotNull
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    @NotNull
    private BigDecimal payAmount;
}

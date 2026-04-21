package com.ygm.order.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 客户端创建订单请求 DTO，字段与 {@code ygm_order} 可写列对齐（不含系统自动字段）。
 */
@Data
public class OrderCreateRequest {

    @NotNull
    private Integer orderType;
    /**
     * 服务地址快照 JSON（建议与地址列表项结构一致，含 id、contactName、省市区、address 等）。
     */
    @NotBlank
    private String addressInfo;
    private String catInfo;
    @NotNull
    private Date serviceStartTime;
    @NotNull
    private Date serviceEndTime;
    private Integer serviceDays;
    private String specialRequirements;
    @NotNull
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    @NotNull
    private BigDecimal payAmount;
}

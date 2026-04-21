package com.ygm.order.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发起服务订单诉求
 */
@Data
public class OrderDisputeCreateRequest {

    @NotBlank
    @Size(max = 128)
    private String title;

    @NotBlank
    private String description;

    /** 1服务质量 2费用 3其他 */
    @NotNull
    private Integer disputeType;
}

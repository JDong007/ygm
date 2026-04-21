package com.ygm.order.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 先选喵洁士，再创建并直接分配订单。
 */
@Data
public class OrderSubmitAssignedRequest {

    @NotNull
    @Valid
    private OrderCreateRequest order;

    /**
     * {@code ygm_cleaner_profile.id}
     */
    @NotNull
    private Long cleanerProfileId;
}


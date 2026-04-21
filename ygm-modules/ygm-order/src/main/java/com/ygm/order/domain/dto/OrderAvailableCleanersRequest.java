package com.ygm.order.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 不创建订单，按表单参数计算可选喵洁士。
 */
@Data
public class OrderAvailableCleanersRequest {

    @NotNull
    @Valid
    private OrderCreateRequest order;

    /**
     * 可选：服务城市筛选。
     */
    private String city;
}


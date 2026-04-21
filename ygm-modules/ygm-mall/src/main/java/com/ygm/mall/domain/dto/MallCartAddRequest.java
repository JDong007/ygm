package com.ygm.mall.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MallCartAddRequest {

    @NotNull
    private Long skuId;
    @NotNull
    @Min(1)
    private Integer quantity;
}

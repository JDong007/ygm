package com.ygm.mall.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MallOrderCreateRequest {

    /** 收货地址（用户侧地址库主键），可空：线下自提等 */
    private Long addressId;

    @NotEmpty
    @Valid
    private List<MallOrderLineRequest> lines;

    @Data
    public static class MallOrderLineRequest {
        @NotNull
        private Long skuId;
        @NotNull
        private Integer quantity;
    }
}

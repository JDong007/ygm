package com.ygm.mall.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MallPayPrepayRequest {

    @NotNull(message = "支付方式不能为空")
    private Integer payWay;

    private String wxOpenid;
}

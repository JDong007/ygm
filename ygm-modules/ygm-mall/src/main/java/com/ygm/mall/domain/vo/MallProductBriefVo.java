package com.ygm.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MallProductBriefVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String productName;
    private String mainImage;
    private BigDecimal salePrice;
    private Integer stock;
    private Integer isGroupBuy;
}

package com.ygm.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class MallProductDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String productName;
    private String productDesc;
    private String mainImage;
    private BigDecimal salePrice;
    private Integer stock;
    private Integer isGroupBuy;
    private List<MallSkuVo> skus;
}

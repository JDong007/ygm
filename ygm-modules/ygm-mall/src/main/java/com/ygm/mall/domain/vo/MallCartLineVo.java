package com.ygm.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MallCartLineVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long cartId;
    private Long skuId;
    private Long productId;
    private String productName;
    private String skuName;
    private String mainImage;
    private BigDecimal unitPrice;
    private Integer quantity;
    private Integer isSelected;
}

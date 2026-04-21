package com.ygm.mall.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("ygm_mall_sku")
public class MallSku implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private String skuName;
    private BigDecimal salePrice;
    private BigDecimal costPrice;
    private Integer stock;
    private String skuAttrs;
    private Date createdAt;
    private Date updatedAt;
}

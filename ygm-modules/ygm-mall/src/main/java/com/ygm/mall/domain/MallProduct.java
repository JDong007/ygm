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
@TableName("ygm_mall_product")
public class MallProduct implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String productName;
    private String productDesc;
    private String mainImage;
    private Integer merchantType;
    private Integer isSubscription;
    private BigDecimal subscriptionDiscount;
    private Integer isGroupBuy;
    private Date groupBuyEndAt;
    private BigDecimal salePrice;
    private Integer stock;
    private Integer salesCount;
    private Integer isHot;
    private Integer status;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}

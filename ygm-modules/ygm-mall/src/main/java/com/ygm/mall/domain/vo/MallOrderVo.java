package com.ygm.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class MallOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String orderNo;
    private Integer orderType;
    private BigDecimal totalAmount;
    private BigDecimal charityAmount;
    private Integer status;
    private Long addressId;
    private Integer payStatus;
    private Date createdAt;
    private List<MallOrderItemVo> items;
}

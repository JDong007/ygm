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
@TableName("ygm_mall_order")
public class MallOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String orderNo;
    /** 1普通 2团购 3订阅 */
    private Integer orderType;
    private BigDecimal totalAmount;
    private BigDecimal charityAmount;
    /** 0待支付 1待发货 2待收货 3已完成 4已取消 */
    private Integer status;
    private Long addressId;
    private Integer payStatus;
    private String logisticsCarrier;
    private String logisticsTrackingNo;
    private String logisticsNodes;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}

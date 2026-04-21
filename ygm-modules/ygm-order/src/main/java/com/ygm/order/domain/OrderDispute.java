package com.ygm.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * {@code ygm_order_dispute}
 */
@Data
@TableName("ygm_order_dispute")
public class OrderDispute implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long initiatorUserId;
    private Long respondentUserId;
    /** 1服务质量 2费用 3其他 */
    private Integer disputeType;
    private String title;
    private String description;
    /** 0已提交 1处理中 2待对方 3已解决 4已驳回 5已撤销 */
    private Integer status;
    private String resolutionSummary;
    private BigDecimal refundAmount;
    /** 0无 1待发起 2处理中 3已完成 4失败 */
    private Integer refundStatus;
    private String tenantId;
    private Date createdAt;
    private Date updatedAt;
    private Date closedAt;
}

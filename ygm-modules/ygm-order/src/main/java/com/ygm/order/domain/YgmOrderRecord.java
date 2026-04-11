package com.ygm.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单服务过程记录表 {@code ygm_order_record}（到达、铲屎、异常上报等由 {@code record_type} 区分）。
 */
@Data
@TableName("ygm_order_record")
public class YgmOrderRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    /** 记录类型，字典或枚举由产品约定 */
    private Integer recordType;
    private String content;
    private String photos;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer isAbnormal;
    private Integer abnormalType;
    private LocalDateTime createdAt;
}

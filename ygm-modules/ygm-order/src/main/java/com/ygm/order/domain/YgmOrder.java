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
 * 服务订单主表 {@code ygm_order}；{@code mjs_id} 存喵洁士 profile 主键，非用户主键。
 */
@Data
@TableName("ygm_order")
public class YgmOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 业务订单号，对外展示 */
    private String orderNo;
    /** 服务类型，见 {@link com.ygm.order.domain.enums.YgmOrderType} */
    private Integer orderType;
    /** 下单用户 */
    private Long userId;
    /** 已指派喵洁士：{@code ygm_cleaner_profile.id} */
    private Long mjsId;
    /** 服务地址：{@code ygm_user_address.id} */
    private Long addressId;
    private Integer catCount;
    private String catInfo;
    private LocalDateTime serviceStartTime;
    private LocalDateTime serviceEndTime;
    private Integer serviceDuration;
    private Integer serviceDays;
    private String specialRequirements;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer payWay;
    private LocalDateTime payTime;
    private Integer payStatus;
    /** 订单生命周期状态，见 {@link com.ygm.order.domain.enums.YgmOrderStatus} */
    private Integer status;
    private String cancelReason;
    private LocalDateTime assignTime;
    private LocalDateTime startTime;
    private LocalDateTime completeTime;
    private Long emergencyContactId;
    private BigDecimal platformCommission;
    private BigDecimal cleanerIncome;
    private Integer settleStatus;
    private LocalDateTime settleTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** 非空表示软删 */
    private LocalDateTime deletedAt;
}

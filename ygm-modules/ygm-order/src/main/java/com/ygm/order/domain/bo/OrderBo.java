package com.ygm.order.domain.bo;

import com.ygm.order.domain.Order;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 服务订单主表 {@code ygm_order} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Order.class, reverseConvertGenerate = false)
public class OrderBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    private String orderNo;

    @NotNull(message = "orderType不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer orderType;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    private Long mjsId;

    private Long addressId;

    @NotBlank(message = "addressInfo不能为空", groups = {AddGroup.class})
    private String addressInfo;

    private Integer catCount;
    private String catInfo;
    private Date serviceStartTime;
    private Date serviceEndTime;
    private Integer serviceDuration;
    private Integer serviceDays;
    private String specialRequirements;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer payWay;
    private Date payTime;
    private Integer payStatus;
    private Integer status;
    private String cancelReason;
    private Date assignTime;
    private Date startTime;
    private Date completeTime;
    private Long emergencyContactId;
    private BigDecimal platformCommission;
    private BigDecimal cleanerIncome;
    private Integer settleStatus;
    private Date settleTime;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}


package com.ygm.order.domain.bo;

import com.ygm.order.domain.OrderRecord;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单服务过程记录表 {@code ygm_order_record} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = OrderRecord.class, reverseConvertGenerate = false)
public class OrderRecordBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "orderId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long orderId;

    private Integer recordType;
    private String content;
    private String photos;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer isAbnormal;
    private Integer abnormalType;
    private Date createdAt;
}


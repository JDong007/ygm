package com.ygm.order.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.order.domain.OrderRecord;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单服务过程记录表 {@code ygm_order_record} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = OrderRecord.class)
public class OrderRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("记录ID")
    private Long id;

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


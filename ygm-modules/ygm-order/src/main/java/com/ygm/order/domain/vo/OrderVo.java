package com.ygm.order.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.order.domain.Order;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import com.ygm.user.api.domain.vo.RemoteCatProfileVo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 服务订单主表 {@code ygm_order} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Order.class)
public class OrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("订单ID")
    private Long id;

    @ExcelProperty("订单号")
    private String orderNo;

    private Integer orderType;
    private Long userId;
    private Long mjsId;
    /** 详情接口填充：已指派时由喵洁士服务按 {@code mjs_id} 查询 */
    private CleanerDetailVo mjsProfile;
    private Long addressId;
    private String addressInfo;
    private Integer catCount;
    private String catInfo;
    /** 详情接口填充：由用户服务按 {@code cat_info} 内档案 ID 查询 */
    private List<RemoteCatProfileVo> catProfiles;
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


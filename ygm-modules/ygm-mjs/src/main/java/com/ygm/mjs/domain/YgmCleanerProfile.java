package com.ygm.mjs.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 喵洁士资料，对应表 {@code ygm_cleaner_profile}
 */
@Data
@TableName("ygm_cleaner_profile")
public class YgmCleanerProfile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String mjsNo;
    private Integer serviceYears;
    private String catTypes;
    private Integer hasFirstAid;
    private String intro;
    private Integer level;
    private String levelName;
    private Integer totalOrders;
    private Integer completedOrders;
    private BigDecimal rating;
    private BigDecimal goodRate;
    private BigDecimal repurchaseRate;
    private BigDecimal depositAmount;
    private Integer depositStatus;
    private Integer insuranceStatus;
    private Integer applyStatus;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}

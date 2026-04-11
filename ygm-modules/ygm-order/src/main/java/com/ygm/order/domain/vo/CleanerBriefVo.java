package com.ygm.order.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单「可选喵洁士」列表中的简要展示字段。
 */
@Data
public class CleanerBriefVo {
    /** {@code ygm_cleaner_profile.id} */
    private Long id;
    private String mjsNo;
    private BigDecimal rating;
    private Integer level;
}

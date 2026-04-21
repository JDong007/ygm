package com.ygm.mjs.api.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 猫洁士详情页展示字段（跨服务复用）。
 */
@Data
public class CleanerDetailVo implements Serializable {

    private Long id;
    private Long userId;
    private String mjsNo;

    /** 展示用昵称（来自用户域） */
    private String nickname;
    /** 展示用头像（可能为 URL 或资源 OSS 主键字符串） */
    private String avatar;

    private BigDecimal rating;
    private Integer level;
    private String levelName;

    private Integer totalOrders;
    private Integer completedOrders;

    /** 0未缴 1已缴 */
    private Integer depositStatus;
    /** 0未购 1已购 */
    private Integer insuranceStatus;

    /** 0未申请 1待审核 2培训中 3已通过 4拒绝 */
    private Integer applyStatus;

    private Integer status;

    private Integer serviceYears;
    private String catTypes;
    private String intro;
}


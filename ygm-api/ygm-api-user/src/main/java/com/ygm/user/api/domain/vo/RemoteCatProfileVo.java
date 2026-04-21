package com.ygm.user.api.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 猫咪档案 Dubbo 传输对象（订单详情等跨服务展示）。
 */
@Data
public class RemoteCatProfileVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String catNo;
    private Long userId;
    private String catName;
    private String avatar;
    private Long avatarOssId;
    private String breed;
    /** ISO-8601 日期字符串，如 2024-03-15 */
    private String birthday;
    private Integer gender;
    private BigDecimal weight;
    private String color;
    private String characterTags;
    private Integer isNeutered;
    private String neuterDate;
    private Integer healthStatus;
    private String medicalHistory;
    private String dietHabits;
    private String emergencyNotes;
    private Integer cardStyle;
    private Integer isPublic;
    private Long relativeCatId;
    private Date createdAt;
    private Date updatedAt;
}

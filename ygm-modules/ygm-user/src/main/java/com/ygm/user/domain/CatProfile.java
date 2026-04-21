package com.ygm.user.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 猫咪档案 {@code ygm_cat_profile}；{@code cat_no} 业务唯一，{@code deleted_at} 非空为软删。
 */
@Data
@TableName("ygm_cat_profile")
public class CatProfile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 展示用猫咪编号 */
    private String catNo;
    /** 所属铲屎官 */
    private Long userId;
    private String catName;
    private String avatar;
    /** 头像在资源服务 OSS 表中的主键，可与 avatar URL 并存 */
    private Long avatarOssId;
    private String breed;
    private LocalDate birthday;
    private Integer gender;
    private BigDecimal weight;
    private String color;
    private String characterTags;
    private Integer isNeutered;
    private LocalDate neuterDate;
    private Integer healthStatus;
    private String medicalHistory;
    private String dietHabits;
    private String emergencyNotes;
    private Integer cardStyle;
    private Integer isPublic;
    private Integer viewCount;
    private Integer rubCount;
    private Long relativeCatId;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}

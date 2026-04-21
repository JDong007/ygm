package com.ygm.user.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.user.domain.CatProfile;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 猫咪档案 {@code ygm_cat_profile} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = CatProfile.class)
public class CatProfileVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("猫咪ID")
    private Long id;

    @ExcelProperty("猫咪编号")
    private String catNo;

    private Long userId;

    @ExcelProperty("猫咪名")
    private String catName;

    private String avatar;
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


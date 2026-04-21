package com.ygm.user.domain.bo;

import com.ygm.user.domain.CatProfile;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 猫咪档案 {@code ygm_cat_profile} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = CatProfile.class, reverseConvertGenerate = false)
public class CatProfileBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotBlank(message = "catNo不能为空", groups = {EditGroup.class})
    private String catNo;

    @NotNull(message = "userId不能为空", groups = {EditGroup.class})
    private Long userId;

    @NotBlank(message = "catName不能为空", groups = {AddGroup.class, EditGroup.class})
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


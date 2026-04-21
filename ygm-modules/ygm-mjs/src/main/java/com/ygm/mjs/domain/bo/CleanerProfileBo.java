package com.ygm.mjs.domain.bo;

import com.ygm.mjs.domain.CleanerProfile;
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
 * 喵洁士资料 {@code ygm_cleaner_profile} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = CleanerProfile.class, reverseConvertGenerate = false)
public class CleanerProfileBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    private String mjsNo;
    private Integer serviceYears;
    private String catTypes;
    private Integer hasFirstAid;
    /** 身份证正面资源 OSS 主键（sys_oss.oss_id） */
    private Long idCardFrontOssId;
    /** 身份证反面资源 OSS 主键（sys_oss.oss_id） */
    private Long idCardBackOssId;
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
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}


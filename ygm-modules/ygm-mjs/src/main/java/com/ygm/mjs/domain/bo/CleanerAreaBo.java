package com.ygm.mjs.domain.bo;

import com.ygm.mjs.domain.CleanerArea;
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
 * 喵洁士服务区域 {@code ygm_cleaner_area} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = CleanerArea.class, reverseConvertGenerate = false)
public class CleanerAreaBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "cleanerId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long cleanerId;

    private String province;
    private String city;
    private String district;
    private String street;
    private BigDecimal centerLongitude;
    private BigDecimal centerLatitude;
    private Integer serviceRadius;
    private Date createdAt;
    private Date updatedAt;
}


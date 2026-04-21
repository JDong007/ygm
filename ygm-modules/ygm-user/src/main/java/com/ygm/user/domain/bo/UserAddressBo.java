package com.ygm.user.domain.bo;

import com.ygm.user.domain.UserAddress;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户服务地址 {@code ygm_user_address} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = UserAddress.class, reverseConvertGenerate = false)
public class UserAddressBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    @NotBlank(message = "contactName不能为空", groups = {AddGroup.class, EditGroup.class})
    private String contactName;

    @NotBlank(message = "contactPhone不能为空", groups = {AddGroup.class, EditGroup.class})
    private String contactPhone;

    private String province;
    private String city;
    private String district;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer houseType;
    private String doorPwd;
    private Integer hasPet;
    private Integer petCount;
    private String remark;
    private Integer isDefault;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}


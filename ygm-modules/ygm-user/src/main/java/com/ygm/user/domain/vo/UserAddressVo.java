package com.ygm.user.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.user.domain.UserAddress;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户服务地址 {@code ygm_user_address} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = UserAddress.class)
public class UserAddressVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("地址ID")
    private Long id;

    private Long userId;

    @ExcelProperty("联系人")
    private String contactName;

    @ExcelProperty("联系人电话")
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


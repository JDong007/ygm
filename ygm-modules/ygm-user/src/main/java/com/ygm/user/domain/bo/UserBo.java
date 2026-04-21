package com.ygm.user.domain.bo;

import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.user.domain.User;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.time.LocalDate;
import java.util.Date;

/**
 * 用户主表 {@code ygm_user} 业务对象
 *
 * @author ygm
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = User.class, reverseConvertGenerate = false)
public class UserBo extends BaseEntity {

    @NotNull(message = "用户ID不能为空", groups = { EditGroup.class })
    private Long id;

    @NotBlank(message = "用户编号不能为空", groups = { AddGroup.class, EditGroup.class })
    @ExcelProperty("用户编号")
    private String userNo;

    @NotBlank(message = "用户名不能为空", groups = { AddGroup.class, EditGroup.class })
    @ExcelProperty("用户名")
    private String username;

    /** 密码（BCrypt），新增时必填 */
    @NotBlank(message = "密码不能为空", groups = { AddGroup.class })
    private String password;

    @NotBlank(message = "手机号不能为空", groups = { AddGroup.class, EditGroup.class })
    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("昵称")
    private String nickname;

    @ExcelProperty("头像")
    private String avatar;

    private Integer gender;

    private LocalDate birthday;

    private String email;

    /** user / mjs / all */
    @NotBlank(message = "用户类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String userType;

    /** 0禁用 1正常 2黑名单 */
    @NotNull(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Integer status;

    private String emergencyContactName;

    private String emergencyContactPhone;

    private Integer pointBalance;

    private String openId;

    private String unionId;

    private Date lastLoginTime;

    private String lastLoginIp;

    private Date deletedAt;
}

package com.ygm.user.api.domain.bo;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

/**
 * 用户信息业务对象 sys_user
 *
 * @author Michelle.Chung
 */
@Data
@NoArgsConstructor
public class RemoteUserBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 用户编号
     */
    private String userNo;

    /**
     * 用户名
     */
    private String username;

    /** 密码（BCrypt），新增时必填 */
    private String password;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 昵称
     */
    private String nickname;


    /** 微信 openid */
    private String openId;

    /** 微信 unionid */
    private String unionId;

    /**
     * 头像
     */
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

    private Date lastLoginTime;

    private String lastLoginIp;

    private Date deletedAt;


}

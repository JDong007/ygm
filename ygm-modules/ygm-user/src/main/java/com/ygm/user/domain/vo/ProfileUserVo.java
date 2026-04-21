package com.ygm.user.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;


/**
 * 用户信息视图对象 sys_user
 *
 * @author Lion Li
 */
@Data
public class ProfileUserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户主键（端上用于「我的」与互动归属判断） */
    private Long id;

    private String userNo;

    private String username;

    private String phone;

    private String nickname;

    private String avatar;

    private Integer gender;

    private LocalDate birthday;

    private String email;

    private String userType;

    private Integer status;

    private String emergencyContactName;

    private String emergencyContactPhone;

    private Integer pointBalance;

    private Date lastLoginTime;

    private String lastLoginIp;

    private Date createdAt;

    private Date updatedAt;

    private Date deletedAt;

}

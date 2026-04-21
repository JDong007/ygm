package com.ygm.user.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.user.domain.User;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

/**
 * 用户主表 {@code ygm_user} 视图对象
 *
 * @author ygm
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = User.class)
public class UserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("用户ID")
    private Long id;

    @ExcelProperty("用户编号")
    private String userNo;

    @ExcelProperty("用户名")
    private String username;

    private String password;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("昵称")
    private String nickname;

    @ExcelProperty("头像")
    private String avatar;

    private Integer gender;

    private LocalDate birthday;

    private String email;

    @ExcelProperty("用户类型")
    private String userType;

    @ExcelProperty("状态")
    private Integer status;

    private String emergencyContactName;

    private String emergencyContactPhone;

    private Integer pointBalance;

    private String openId;

    private String unionId;

    private Date lastLoginTime;

    private String lastLoginIp;

    private Date createdAt;

    private Date updatedAt;

    private Date deletedAt;
}

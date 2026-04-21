package com.ygm.user.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

/**
 * 用户主表 {@code ygm_user}
 *
 * @author ygm
 */
@Data
@TableName("ygm_user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId("id")
    private Long id;

    /** 用户编号 */
    @TableField("user_no")
    private String userNo;

    /** 用户名（登录用） */
    private String username;

    /** 密码（BCrypt） */
    private String password;

    /** 手机号 */
    private String phone;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatar;

    /** 性别：0未知 1男 2女 */
    private Integer gender;

    /** 生日 */
    private LocalDate birthday;

    /** 邮箱 */
    private String email;

    /** 用户类型：user-铲屎官，mjs-喵洁士，all-两者皆是 */
    @TableField("user_type")
    private String userType;

    /** 状态：0禁用 1正常 2黑名单 */
    private Integer status;

    /** 紧急联系人姓名 */
    @TableField("emergency_contact_name")
    private String emergencyContactName;

    /** 紧急联系人电话 */
    @TableField("emergency_contact_phone")
    private String emergencyContactPhone;

    /** 积分余额 */
    @TableField("point_balance")
    private Integer pointBalance;

    /** 微信 openid */
    @TableField("open_id")
    private String openId;

    /** 微信 unionid */
    @TableField("union_id")
    private String unionId;

    /** 最近登录时间 */
    @TableField("last_login_time")
    private Date lastLoginTime;

    /** 最近登录 IP */
    @TableField("last_login_ip")
    private String lastLoginIp;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;

    @TableField("deleted_at")
    private Date deletedAt;
}

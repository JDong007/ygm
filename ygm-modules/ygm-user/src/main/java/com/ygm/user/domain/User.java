package com.ygm.user.domain;

import cn.idev.excel.annotation.ExcelProperty;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Date;

import java.io.Serial;

/**
 * 用户基础信息对象 users
 *
 * @author JingDong
 * @date 2026-04-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "id")
    private Long userId;

    /**
     * 微信openid
     */
    private String openid;

    /**
     * 微信unionid
     */
    private String unionid;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号（加密存储）
     */
    private String idCard;

    /**
     * 身份证正面照
     */
    private String idCardFrontUrl;

    /**
     * 身份证反面照
     */
    private String idCardBackUrl;

    /**
     * 头像
     */
    private String avatarUrl;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 角色：1-铲屎官，2-喵洁士，3-两者皆是
     */
    private Long role;

    /** 1铲屎官 2喵洁士 3双重身份，对应合约 {@code ygm_user.user_type} */
    @TableField("user_type")
    private Integer userType;

    /**
     * 状态：0-待认证，1-正常，2-冻结，3-注销
     */
    private Long status;

    /**
     * 客户端
     */
    private String clientKey;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 登录ip
     */
    private String loginIp;

    /**
     * 登录时间
     */
    private Date loginDate;

    /**
     *
     */
    private Date createdAt;

    /**
     *
     */
    private Date updatedAt;


}

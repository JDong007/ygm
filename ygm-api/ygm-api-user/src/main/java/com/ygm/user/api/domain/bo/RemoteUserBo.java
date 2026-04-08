package com.ygm.user.api.domain.bo;


import cn.idev.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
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

    /**
     * 用户ID
     */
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

    private String password;

    /**
     * 角色：user-铲屎官，mjs-喵洁士，all-两者皆是
     */
    private String role;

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
     *
     */
    private Date createdAt;

    /**
     *
     */
    private Date updatedAt;

    /**
     * 租户id
     */
    private String tenantId;


}

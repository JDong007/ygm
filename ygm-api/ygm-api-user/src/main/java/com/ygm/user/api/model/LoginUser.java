package com.ygm.user.api.model;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 用户信息
 *
 * @author ygm
 */
@Data
@NoArgsConstructor
public class LoginUser implements Serializable {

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

    private String password;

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


    private String tenantId;

    /**
     * 获取登录id
     */
    public String getLoginId() {
        if (role == null) {
            throw new IllegalArgumentException("用户类型不能为空");
        }
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return role + ":" + userId;
    }

}

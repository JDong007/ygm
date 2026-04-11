package com.ygm.user.domain.dto;

import cn.idev.excel.annotation.ExcelProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求DTO
 *
 * @author JingDong
 * @date 2026-04-03
 */
@Data
public class LoginDto {

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @ExcelProperty(value = "用户名")
    private String username;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String code;

    /**
     * 微信openid（微信登录时使用）
     */
    private String openid;

    /**
     * 微信unionid（微信登录时使用）
     */
    private String unionid;
}

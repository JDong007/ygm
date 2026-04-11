package com.ygm.user.domain.vo;

import java.util.Date;

import com.ygm.user.domain.User;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;


/**
 * 用户基础信息视图对象 users
 *
 * @author JingDong
 * @date 2026-04-03
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = User.class)
public class UserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 微信openid
     */
    @ExcelProperty(value = "微信openid")
    private String openid;

    /**
     * 微信unionid
     */
    @ExcelProperty(value = "微信unionid")
    private String unionid;

    /**
     * 手机号
     */
    @ExcelProperty(value = "手机号")
    private String phone;

    @ExcelProperty(value = "用户名")
    private String username;

    /**
     * 真实姓名
     */
    @ExcelProperty(value = "真实姓名")
    private String realName;

    /**
     * 身份证号（加密存储）
     */
    @ExcelProperty(value = "身份证号", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "加=密存储")
    private String idCard;

    /**
     * 身份证正面照
     */
    @ExcelProperty(value = "身份证正面照")
    private String idCardFrontUrl;

    /**
     * 身份证反面照
     */
    @ExcelProperty(value = "身份证反面照")
    private String idCardBackUrl;

    /**
     * 头像
     */
    @ExcelProperty(value = "头像")
    private String avatarUrl;

    /**
     * 昵称
     */
    @ExcelProperty(value = "昵称")
    private String nickname;

    @ExcelProperty(value = "用户类型")
    private Integer userType;

    /**
     * 角色：1-铲屎官，2-喵洁士，3-两者皆是
     */
    @ExcelProperty(value = "角色：1-铲屎官，2-喵洁士，3-两者皆是")
    private Long role;

    /**
     * 状态：0-待认证，1-正常，2-冻结，3-注销
     */
    @ExcelProperty(value = "状态：0-待认证，1-正常，2-冻结，3-注销")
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
    private String loginDate;

    /**
     *
     */
    @ExcelProperty(value = "")
    private Date createdAt;

    /**
     *
     */
    @ExcelProperty(value = "")
    private Date updatedAt;

    /**
     * 租户ID
     */
    @ExcelProperty(value = "租户ID")
    private String tenantId;

}

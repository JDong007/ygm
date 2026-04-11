package com.ygm.user.domain.bo;

import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.user.domain.User;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import java.util.Date;

/**
 * 用户基础信息业务对象 users
 *
 * @author JingDong
 * @date 2026-04-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = User.class, reverseConvertGenerate = false)
public class UserBo extends BaseEntity {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 微信openid
     */
    @NotBlank(message = "微信openid不能为空", groups = { AddGroup.class, EditGroup.class })
    private String openid;

    /**
     * 微信unionid
     */
    private String unionid;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空", groups = { AddGroup.class, EditGroup.class })
    private String phone;

    @ExcelProperty(value = "用户名")
    private String username;

    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String realName;

    /**
     * 身份证号（加密存储）
     */
    @NotBlank(message = "身份证号（加密存储）不能为空", groups = { AddGroup.class, EditGroup.class })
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

    /** 与合约 ygm_user.user_type 一致 */
    private Integer userType;

    /**
     * 角色：1-铲屎官，2-喵洁士，3-两者皆是
     */
    @NotNull(message = "角色：1-铲屎官，2-喵洁士，3-两者皆是不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long role;

    /**
     * 状态：0-待认证，1-正常，2-冻结，3-注销
     */
    @NotNull(message = "状态：0-待认证，1-正常，2-冻结，3-注销不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long status;

    /**
     *
     */
    private Date createdAt;

    /**
     *
     */
    private Date updatedAt;


}

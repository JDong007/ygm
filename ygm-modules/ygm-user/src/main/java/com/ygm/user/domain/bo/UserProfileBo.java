package com.ygm.user.domain.bo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.ygm.common.core.constant.RegexConstants;
import com.ygm.common.core.xss.Xss;
import com.ygm.common.mybatis.core.domain.BaseEntity;
import com.ygm.common.sensitive.annotation.Sensitive;
import com.ygm.common.sensitive.core.SensitiveStrategy;

import java.time.LocalDate;

/**
 * @Description:
 * @Author: HJD
 * @CreateDate: 2026/4/14 15:39
 * @UpdateUser: HJD
 * @UpdateDate: 2026/4/14 15:39
 * @UpdateRemark:
 * @Version: 1.0
 */

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserProfileBo extends BaseEntity {

    /**
     * 手机号码
     */
    @Sensitive(strategy = SensitiveStrategy.PHONE)
    @Pattern(regexp = RegexConstants.MOBILE, message = "手机号格式不正确")
    private String phone;

    /**
     * 用户昵称
     */
    @Xss(message = "用户昵称不能包含脚本字符")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过{max}个字符")
    private String nickname;

    /**
     * 用户性别（0未知 1男 2女）
     */
    private Integer gender;

    /**
     * 用户生日
     */
    private LocalDate birthday;

    /**
     * 用户邮箱
     */
    @Sensitive(strategy = SensitiveStrategy.EMAIL)
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过{max}个字符")
    private String email;

}

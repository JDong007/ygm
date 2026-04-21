package com.ygm.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.StringUtils;
import com.ygm.common.encrypt.annotation.ApiEncrypt;
import com.ygm.common.idempotent.annotation.RepeatSubmit;
import com.ygm.common.log.annotation.Log;
import com.ygm.common.log.enums.BusinessType;
import com.ygm.common.mybatis.helper.DataPermissionHelper;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.user.domain.bo.UserBo;
import com.ygm.user.domain.bo.UserPasswordBo;
import com.ygm.user.domain.bo.UserProfileBo;
import com.ygm.user.domain.vo.ProfileUserVo;
import com.ygm.user.domain.vo.UserVo;
import com.ygm.user.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 个人信息 业务处理
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/profile")
public class UserProfileController extends BaseController {

    private final IUserService userService;

    /**
     * 个人信息
     */
    @GetMapping
    public R<ProfileUserVo> profile() {
        UserVo user = userService.selectUserById(LoginHelper.getUserId());
        // 单独做一个vo专门给个人中心用 避免数据被脱敏
        ProfileUserVo profileUser = BeanUtil.toBean(user, ProfileUserVo.class);
        return R.ok(profileUser);
    }

    /**
     * 修改用户信息
     */
    @RepeatSubmit
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> updateProfile(@Validated @RequestBody UserProfileBo profile) {
        UserBo user = BeanUtil.toBean(profile, UserBo.class);
        user.setId(LoginHelper.getUserId());
        String username = LoginHelper.getUsername();
        if (StringUtils.isNotEmpty(user.getPhone()) && !userService.checkPhoneUnique(user)) {
            return R.fail("修改用户'" + username + "'失败，手机号码已存在");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
            return R.fail("修改用户'" + username + "'失败，邮箱账号已存在");
        }
        int rows = DataPermissionHelper.ignore(() -> userService.updateUserProfile(user));
        if (rows > 0) {
            return R.ok();
        }
        return R.fail("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     *
     * @param bo 新旧密码
     */
    @RepeatSubmit
    @ApiEncrypt
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public R<Void> updatePwd(@Validated @RequestBody UserPasswordBo bo) {
        UserVo user = userService.selectUserById(LoginHelper.getUserId());
        String password = user.getPassword();
        if (!BCrypt.checkpw(bo.getOldPassword(), password)) {
            return R.fail("修改密码失败，旧密码错误");
        }
        if (BCrypt.checkpw(bo.getNewPassword(), password)) {
            return R.fail("新密码不能与旧密码相同");
        }
        int rows = DataPermissionHelper.ignore(() -> userService.resetUserPwd(user.getId(), BCrypt.hashpw(bo.getNewPassword())));
        if (rows > 0) {
            return R.ok();
        }
        return R.fail("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     *
     * @param ossId 用户头像ossId
     */
    @RepeatSubmit
    @GlobalTransactional(rollbackFor = Exception.class)
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    /** 绑定已上传至资源服务的头像 ossId（文件需先走 OSS 上传接口）。 */
    @PostMapping("/avatar/{ossId}")
    public R<Void> avatar(@PathVariable Long ossId) {
        userService.updateUserAvatar(LoginHelper.getUserId(), ossId);
        return R.ok();
    }

    /**
     * 用户头像信息
     *
     * @param imgUrl 头像地址
     */
    public record AvatarVo(String imgUrl) {}

}

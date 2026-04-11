package com.ygm.user.dubbo;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.dromara.common.core.enums.UserStatus;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.exception.user.UserException;
import org.dromara.common.core.utils.DateUtils;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.helper.DataPermissionHelper;
import org.dromara.common.tenant.helper.TenantHelper;
import org.springframework.stereotype.Service;
import com.ygm.user.api.RemoteUserService;
import com.ygm.user.api.domain.bo.RemoteUserBo;
import com.ygm.user.api.model.LoginUser;
import com.ygm.user.api.model.XcxLoginUser;
import com.ygm.user.domain.User;
import com.ygm.user.domain.bo.UserBo;
import com.ygm.user.domain.vo.UserVo;
import com.ygm.user.mapper.UserMapper;
import com.ygm.user.service.IUserService;

/**
 * 用户服务
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
@DubboService
public class RemoteUserServiceImpl implements RemoteUserService {

    private final IUserService userService;
    private final UserMapper userMapper;

    /**
     * 通过用户名查询用户信息
     *
     * @param username 用户名
     * @param tenantId 租户id
     * @return 结果
     */
    @Override
    public LoginUser getUserInfo(String username, String tenantId) throws UserException {
        return TenantHelper.dynamic(tenantId, () -> {
            UserVo user = userMapper.selectVoOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
            if (ObjectUtil.isNull(user)) {
                throw new UserException("user.not.exists", username);
            }
            if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
                throw new UserException("user.blocked", username);
            }
            // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
            // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
            return buildLoginUser(user);
        });
    }

    /**
     * 通过用户id查询用户信息
     *
     * @param userId   用户id
     * @param tenantId 租户id
     * @return 结果
     */
    @Override
    public LoginUser getUserInfo(Long userId, String tenantId) throws UserException {
        return TenantHelper.dynamic(tenantId, () -> {
            UserVo user = userMapper.selectVoById(userId);
            if (ObjectUtil.isNull(user)) {
                throw new UserException("user.not.exists", "");
            }
            if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
                throw new UserException("user.blocked", user.getUsername());
            }
            // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
            // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
            return buildLoginUser(user);
        });
    }

    /**
     * 通过手机号查询用户信息
     *
     * @param phone 手机号
     * @param tenantId    租户id
     * @return 结果
     */
    @Override
    public LoginUser getUserInfoByPhone(String phone, String tenantId) throws UserException {
        return TenantHelper.dynamic(tenantId, () -> {
            UserVo sysUser = userMapper.selectVoOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
            if (ObjectUtil.isNull(sysUser)) {
                throw new UserException("user.not.exists", phone);
            }
            if (UserStatus.DISABLE.getCode().equals(sysUser.getStatus())) {
                throw new UserException("user.blocked", phone);
            }
            // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
            // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
            return buildLoginUser(sysUser);
        });
    }

    @Override
    public LoginUser getUserInfoByEmail(String email, String tenantId) throws UserException {
        return null;
    }


    /**
     * 通过openid查询用户信息
     *
     * @param openid openid
     * @return 结果
     */
    @Override
    public XcxLoginUser getUserInfoByOpenid(String openid) throws UserException {
        User user = userService.selectUserByOpenid(openid);
        if (ObjectUtil.isNull(user)) {
            // todo 用户不存在 业务逻辑自行实现
        }
        if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            // todo 用户已被停用 业务逻辑自行实现
        }
        // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
        // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
        XcxLoginUser loginUser = new XcxLoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUsername(user.getUsername());
        loginUser.setNickname(user.getNickname());
        loginUser.setRole(user.getRole());
        loginUser.setOpenid(openid);
        return loginUser;
    }

    /**
     * 注册用户信息
     *
     * @param remoteUserBo 用户信息
     * @return 结果
     */
    @Override
    public Boolean registerUserInfo(RemoteUserBo remoteUserBo) throws UserException, ServiceException {
        UserBo userBo = MapstructUtils.convert(remoteUserBo, UserBo.class);
        String username = userBo.getUsername();
        boolean exist = TenantHelper.dynamic(remoteUserBo.getTenantId(), () -> {
            return userMapper.exists(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, userBo.getUsername()));
        });
        if (exist) {
            throw new UserException("user.register.save.error", username);
        }
        return userService.registerUser(userBo, remoteUserBo.getTenantId());
    }

    /**
     * 通过用户ID查询用户账户
     *
     * @param userId 用户ID
     * @return 用户账户
     */
    @Override
    public String selectUserNameById(Long userId) {
        return userService.selectUserNameById(userId);
    }

    /**
     * 通过用户ID查询用户昵称
     *
     * @param userId 用户ID
     * @return 用户昵称
     */
    @Override
    public String selectNicknameById(Long userId) {
        return userService.selectNicknameById(userId);
    }

    @Override
    public String selectPhoneById(Long userId) {
        return "";
    }

    @Override
    public String selectEmailById(Long userId) {
        return "";
    }


    /**
     * 构建登录用户
     */
    private LoginUser buildLoginUser(UserVo userVo) {
        LoginUser loginUser = new LoginUser();
        Long userId = userVo.getUserId();
        loginUser.setTenantId(userVo.getTenantId());
        loginUser.setUserId(userId);
        loginUser.setUsername(userVo.getUsername());
        loginUser.setNickname(userVo.getNickname());
        loginUser.setRole(userVo.getRole());
        return loginUser;
    }

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param ip     IP地址
     */
    @Override
    public void recordLoginInfo(Long userId, String ip) {
        User user = new User();
        user.setUserId(userId);
        user.setLoginIp(ip);
        user.setLoginDate(DateUtils.getNowDate());
        user.setUpdateBy(userId);
        DataPermissionHelper.ignore(() -> userMapper.updateById(user));
    }

}

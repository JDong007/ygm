package com.ygm.user.dubbo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ygm.user.api.RemoteUserService;
import com.ygm.user.api.domain.bo.RemoteUserBo;
import com.ygm.user.api.model.LoginUser;
import com.ygm.user.api.model.XcxLoginUser;
import com.ygm.user.domain.User;
import com.ygm.user.domain.bo.UserBo;
import com.ygm.user.domain.vo.UserVo;
import com.ygm.user.mapper.UserMapper;
import com.ygm.user.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.exception.user.UserException;
import com.ygm.common.core.utils.StringUtils;
import com.ygm.common.mybatis.helper.DataPermissionHelper;
import org.springframework.stereotype.Service;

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
     * @return 结果
     */
    @Override
    public LoginUser getUserInfo(String username) throws UserException {
        UserVo user = userMapper.selectVoOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (ObjectUtil.isNull(user)) {
            throw new UserException("user.not.exists", username);
        }
        assertUserActive(user, username);
        // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
        // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
        return buildLoginUser(user);
    }

    /**
     * 通过用户id查询用户信息
     *
     * @param userId   用户id
     * @return 结果
     */
    @Override
    public LoginUser getUserInfo(Long userId) throws UserException {
        UserVo user = userMapper.selectVoById(userId);
        if (ObjectUtil.isNull(user)) {
            throw new UserException("user.not.exists", "");
        }
        assertUserActive(user, user.getUsername());
        // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
        // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
        return buildLoginUser(user);
    }

    /**
     * 通过手机号查询用户信息
     *
     * @param phone 手机号
     * @return 结果
     */
    @Override
    public LoginUser getUserInfoByPhone(String phone) throws UserException {
        UserVo sysUser = userMapper.selectVoOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (ObjectUtil.isNull(sysUser)) {
            throw new UserException("user.not.exists", phone);
        }
        assertUserActive(sysUser, phone);
        // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
        // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
        return buildLoginUser(sysUser);
    }

    @Override
    public LoginUser getUserInfoByEmail(String email) throws UserException {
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
        if (user.getStatus() == null || user.getStatus() != 1) {
            // todo 用户状态非「正常」，业务逻辑自行实现
        }
        // 框架登录不限制从什么表查询 只要最终构建出 LoginUser 即可
        // 此处可根据登录用户的数据不同 自行创建 loginUser 属性不够用继承扩展就行了
        XcxLoginUser loginUser = new XcxLoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setNickname(user.getNickname());
        loginUser.setUserType(user.getUserType());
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
        // RemoteUserBo 与 UserBo 未配置 @AutoMapper，LinPeilie 无法生成转换器；用属性拷贝 + id 对齐
        UserBo userBo = java.util.Objects.requireNonNull(BeanUtil.toBean(remoteUserBo, UserBo.class));
        if (remoteUserBo.getId() != null) {
            userBo.setId(remoteUserBo.getId());
        }
        userBo.setOpenId(remoteUserBo.getOpenId());
        userBo.setUnionId(remoteUserBo.getUnionId());
        if (StringUtils.isBlank(userBo.getPhone())) {
            userBo.setPhone(userBo.getUsername());
        }
        if (StringUtils.isBlank(userBo.getUserNo())) {
            userBo.setUserNo("U" + IdUtil.fastSimpleUUID().substring(31));
        }
        if (userBo.getStatus() == null) {
            userBo.setStatus(1);
        }
        if (userBo.getGender() == null) {
            userBo.setGender(0);
        }
        if (userBo.getPointBalance() == null) {
            userBo.setPointBalance(0);
        }
        String username = userBo.getUsername();
        boolean exist = userMapper.exists(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, userBo.getUsername()));
        if (exist) {
            throw new UserException("user.register.save.error", username);
        }
        return userService.registerUser(userBo);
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
        Long id = userVo.getId();
        loginUser.setId(id);
        loginUser.setUsername(userVo.getUsername());
        loginUser.setNickname(userVo.getNickname());
        loginUser.setUserType(userVo.getUserType());
        loginUser.setPassword(userVo.getPassword());
        loginUser.setPhone(userVo.getPhone());
        return loginUser;
    }

    /** ygm_user.status：1 正常；其它视为不可登录 */
    private void assertUserActive(UserVo user, String refKey) throws UserException {
        Integer st = user.getStatus();
        if (st == null || st != 1) {
            throw new UserException("user.blocked", refKey);
        }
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
        user.setId(userId);
        user.setLastLoginIp(ip);
        user.setLastLoginTime(DateUtil.date());
        DataPermissionHelper.ignore(() -> userMapper.updateById(user));
    }

}

package com.ygm.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.user.domain.User;
import com.ygm.user.domain.bo.UserBo;
import com.ygm.user.domain.dto.LoginDto;
import com.ygm.user.domain.vo.UserVo;
import com.ygm.user.mapper.UserMapper;
import com.ygm.user.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.ygm.common.core.enums.UserType;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.core.utils.StringUtils;
import com.ygm.common.mybatis.core.page.PageQuery;
import com.ygm.common.mybatis.core.page.TableDataInfo;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 用户主表 ygm_user Service
 *
 * @author ygm
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements IUserService {

    private final UserMapper baseMapper;

    @Override
    public UserVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<UserVo> queryPageList(UserBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<User> lqw = buildQueryWrapper(bo);
        Page<UserVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<UserVo> queryList(UserBo bo) {
        LambdaQueryWrapper<User> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<User> buildQueryWrapper(UserBo bo) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(User::getId);
        lqw.eq(StringUtils.isNotBlank(bo.getUserNo()), User::getUserNo, bo.getUserNo());
        lqw.eq(StringUtils.isNotBlank(bo.getUsername()), User::getUsername, bo.getUsername());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), User::getPhone, bo.getPhone());
        lqw.like(StringUtils.isNotBlank(bo.getNickname()), User::getNickname, bo.getNickname());
        lqw.eq(StringUtils.isNotBlank(bo.getAvatar()), User::getAvatar, bo.getAvatar());
        lqw.eq(bo.getGender() != null, User::getGender, bo.getGender());
        lqw.eq(StringUtils.isNotBlank(bo.getEmail()), User::getEmail, bo.getEmail());
        lqw.eq(StringUtils.isNotBlank(bo.getUserType()), User::getUserType, bo.getUserType());
        lqw.eq(bo.getStatus() != null, User::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getOpenId()), User::getOpenId, bo.getOpenId());
        lqw.eq(StringUtils.isNotBlank(bo.getUnionId()), User::getUnionId, bo.getUnionId());
        lqw.eq(bo.getCreatedAt() != null, User::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, User::getUpdatedAt, bo.getUpdatedAt());
        return lqw;
    }

    @Override
    public Boolean insertByBo(UserBo bo) {
        User add = MapstructUtils.convert(bo, User.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            assert add != null;
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(UserBo bo) {
        User update = MapstructUtils.convert(bo, User.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(User entity) {
        // TODO 唯一约束等校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (Boolean.TRUE.equals(isValid)) {
            // TODO 业务校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public UserVo login(LoginDto loginDto) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getPhone, loginDto.getPhone());
        User user = baseMapper.selectOne(lqw);

        if (user == null) {
            user = new User();
            user.setUserNo("U" + IdUtil.fastSimpleUUID());
            user.setPhone(loginDto.getPhone());
            user.setUsername(StringUtils.isNotBlank(loginDto.getUsername()) ? loginDto.getUsername() : loginDto.getPhone());
            user.setPassword(BCrypt.hashpw("MP_LOGIN_" + loginDto.getPhone(), BCrypt.gensalt()));
            user.setOpenId(loginDto.getOpenid());
            user.setUnionId(loginDto.getUnionid());
            user.setNickname("用户" + loginDto.getPhone().substring(7));
            user.setStatus(1);
            user.setUserType(UserType.USER.getUserType());
            user.setGender(0);
            user.setPointBalance(0);
            baseMapper.insert(user);
        }

        if (user.getStatus() != null && user.getStatus() != 1) {
            if (user.getStatus() == 0) {
                throw new RuntimeException("账号已禁用");
            }
            if (user.getStatus() == 2) {
                throw new RuntimeException("账号已列入黑名单");
            }
            throw new RuntimeException("账号状态异常");
        }

        return MapstructUtils.convert(user, UserVo.class);
    }

    @Override
    public Boolean logout() {
        StpUtil.logout();
        return true;
    }

    @Override
    public UserVo queryByPhone(String phone) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getPhone, phone);
        return baseMapper.selectVoOne(lqw);
    }

    @Override
    public Boolean registerUser(UserBo userBo) {
        User user = MapstructUtils.convert(userBo, User.class);
        return baseMapper.insert(user) > 0;
    }

    @Override
    public String selectUserNameById(Long userId) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getId, userId);
        lqw.select(User::getUsername);
        User user = baseMapper.selectOne(lqw);
        return user != null ? user.getUsername() : "";
    }

    @Override
    public String selectNicknameById(Long userId) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getId, userId);
        lqw.select(User::getNickname);
        User user = baseMapper.selectOne(lqw);
        return user != null ? user.getNickname() : "";
    }

    @Override
    public User selectUserByOpenid(String openid) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getOpenId, openid);
        return baseMapper.selectOne(lqw);
    }

    @Override
    public UserVo selectUserById(Long userId) {
        return baseMapper.selectVoById(userId);
    }

    @Override
    public boolean checkPhoneUnique(UserBo user) {
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, user.getPhone())
                .ne(ObjectUtil.isNotNull(user.getId()), User::getId, user.getId()));
        return !exist;
    }

    @Override
    public boolean checkEmailUnique(UserBo user) {
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, user.getEmail())
                .ne(ObjectUtil.isNotNull(user.getId()), User::getId, user.getId()));
        return !exist;
    }

    @Override
    public Integer updateUserProfile(UserBo user) {
        return baseMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .set(ObjectUtil.isNotNull(user.getNickname()), User::getNickname, user.getNickname())
                        .set(User::getPhone, user.getPhone())
                        .set(User::getEmail, user.getEmail())
                        .set(User::getGender, user.getGender())
                        .set(ObjectUtil.isNotNull(user.getBirthday()),User::getBirthday, user.getBirthday())
                        .eq(User::getId, user.getId()));
    }

    @Override
    public Integer resetUserPwd(Long userId, String password) {
        return baseMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .set(User::getPassword, password)
                        .eq(User::getId, userId));
    }

    /**
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public Boolean updateUserAvatar(Long userId, Long avatar) {
        return baseMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .set(User::getAvatar, avatar)
                        .eq(User::getId, userId)) > 0;
    }
}

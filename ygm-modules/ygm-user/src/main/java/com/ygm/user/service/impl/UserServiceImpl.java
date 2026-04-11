package com.ygm.user.service.impl;

import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import com.ygm.user.domain.bo.UserBo;
import com.ygm.user.domain.dto.LoginDto;
import com.ygm.user.domain.vo.UserVo;
import com.ygm.user.domain.User;
import com.ygm.user.mapper.UserMapper;
import com.ygm.user.service.IUserService;

import java.util.List;
import java.util.Collection;

/**
 * 用户基础信息Service业务层处理
 *
 * @author JingDong
 * @date 2026-04-03
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements IUserService {

    private final UserMapper baseMapper;

    /**
     * 查询用户基础信息
     *
     * @param id 主键
     * @return 用户基础信息
     */
    @Override
    public UserVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 分页查询用户基础信息列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 用户基础信息分页列表
     */
    @Override
    public TableDataInfo<UserVo> queryPageList(UserBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<User> lqw = buildQueryWrapper(bo);
        Page<UserVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的用户基础信息列表
     *
     * @param bo 查询条件
     * @return 用户基础信息列表
     */
    @Override
    public List<UserVo> queryList(UserBo bo) {
        LambdaQueryWrapper<User> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<User> buildQueryWrapper(UserBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(User::getUserId);
        lqw.eq(StringUtils.isNotBlank(bo.getOpenid()), User::getOpenid, bo.getOpenid());
        lqw.eq(StringUtils.isNotBlank(bo.getUnionid()), User::getUnionid, bo.getUnionid());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), User::getPhone, bo.getPhone());
        lqw.like(StringUtils.isNotBlank(bo.getRealName()), User::getRealName, bo.getRealName());
        lqw.eq(StringUtils.isNotBlank(bo.getIdCard()), User::getIdCard, bo.getIdCard());
        lqw.eq(StringUtils.isNotBlank(bo.getIdCardFrontUrl()), User::getIdCardFrontUrl, bo.getIdCardFrontUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getIdCardBackUrl()), User::getIdCardBackUrl, bo.getIdCardBackUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getAvatarUrl()), User::getAvatarUrl, bo.getAvatarUrl());
        lqw.like(StringUtils.isNotBlank(bo.getNickname()), User::getNickname, bo.getNickname());
        lqw.eq(bo.getUserType() != null, User::getUserType, bo.getUserType());
        lqw.eq(bo.getRole() != null, User::getRole, bo.getRole());
        lqw.eq(bo.getStatus() != null, User::getStatus, bo.getStatus());
        lqw.eq(bo.getCreatedAt() != null, User::getCreatedAt, bo.getCreatedAt());
        lqw.eq(bo.getUpdatedAt() != null, User::getUpdatedAt, bo.getUpdatedAt());
        return lqw;
    }

    /**
     * 新增用户基础信息
     *
     * @param bo 用户基础信息
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(UserBo bo) {
        User add = MapstructUtils.convert(bo, User.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            assert add != null;
            bo.setId(add.getUserId());
        }
        return flag;
    }

    /**
     * 修改用户基础信息
     *
     * @param bo 用户基础信息
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(UserBo bo) {
        User update = MapstructUtils.convert(bo, User.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(User entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除用户基础信息信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    /**
     * 用户登录
     *
     * @param loginDto 登录信息
     * @return 用户信息
     */
    @Override
    public UserVo login(LoginDto loginDto) {
        // 根据手机号查询用户
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getPhone, loginDto.getPhone());
        User user = baseMapper.selectOne(lqw);

        // 如果用户不存在，自动注册
        if (user == null) {
            user = new User();
            user.setPhone(loginDto.getPhone());
            user.setUsername(loginDto.getPhone());
            user.setOpenid(loginDto.getOpenid());
            user.setUnionid(loginDto.getUnionid());
            user.setNickname("用户" + loginDto.getPhone().substring(7));
            user.setStatus(0L); // 待认证
            user.setRole(1L); // 默认为铲屎官
            baseMapper.insert(user);
        }

        // 检查用户状态
        if (user.getStatus() == 2L) {
            throw new RuntimeException("账号已被冻结");
        }
        if (user.getStatus() == 3L) {
            throw new RuntimeException("账号已注销");
        }

        return MapstructUtils.convert(user, UserVo.class);
    }

    /**
     * 用户登出
     *
     * @return 是否成功
     */
    @Override
    public Boolean logout() {
        StpUtil.logout();
        return true;
    }

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户基础信息
     */
    @Override
    public UserVo queryByPhone(String phone) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getPhone, phone);
        return baseMapper.selectVoOne(lqw);
    }

    @Override
    public Boolean registerUser(UserBo userBo, String tenantId) {
        User user = MapstructUtils.convert(userBo, User.class);
        return baseMapper.insert(user) > 0;
    }

    @Override
    public String selectUserNameById(Long userId) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getUserId, userId);
        lqw.select(User::getUsername);
        User user = baseMapper.selectOne(lqw);
        if (user != null) {
            return user.getUsername();
        }
        return "";
    }

    @Override
    public String selectNicknameById(Long userId) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getUserId, userId);
        lqw.select(User::getNickname);
        User user = baseMapper.selectOne(lqw);
        if (user != null) {
            return user.getNickname();
        }
        return "";
    }

    @Override
    public User selectUserByOpenid(String openid) {
        LambdaQueryWrapper<User> lqw = Wrappers.lambdaQuery();
        lqw.eq(User::getOpenid, openid);
        return baseMapper.selectOne(lqw);
    }
}

package org.ygm.user.service;

import org.ygm.user.domain.User;
import org.ygm.user.domain.vo.UserVo;
import org.ygm.user.domain.bo.UserBo;
import org.ygm.user.domain.dto.LoginDto;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 用户基础信息Service接口
 *
 * @author JingDong
 * @date 2026-04-03
 */
public interface IUserService {

    /**
     * 查询用户基础信息
     *
     * @param id 主键
     * @return 用户基础信息
     */
    UserVo queryById(Long id);

    /**
     * 分页查询用户基础信息列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 用户基础信息分页列表
     */
    TableDataInfo<UserVo> queryPageList(UserBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的用户基础信息列表
     *
     * @param bo 查询条件
     * @return 用户基础信息列表
     */
    List<UserVo> queryList(UserBo bo);

    /**
     * 新增用户基础信息
     *
     * @param bo 用户基础信息
     * @return 是否新增成功
     */
    Boolean insertByBo(UserBo bo);

    /**
     * 修改用户基础信息
     *
     * @param bo 用户基础信息
     * @return 是否修改成功
     */
    Boolean updateByBo(UserBo bo);

    /**
     * 校验并批量删除用户基础信息信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 用户登录
     *
     * @param loginDto 登录信息
     * @return 用户信息
     */
    UserVo login(LoginDto loginDto);

    /**
     * 用户登出
     *
     * @return 是否成功
     */
    Boolean logout();

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户基础信息
     */
    UserVo queryByPhone(String phone);


    Boolean registerUser(UserBo userBo, String tenantId);

    String selectUserNameById(Long userId);

    String selectNicknameById(Long userId);

    User selectUserByOpenid(String openid);
}

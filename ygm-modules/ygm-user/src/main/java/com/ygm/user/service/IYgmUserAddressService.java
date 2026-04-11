package com.ygm.user.service;

import com.ygm.user.domain.YgmUserAddress;

import java.util.List;

/**
 * 用户服务地址（{@code ygm_user_address}）业务接口，数据范围限定为「当前登录用户」。
 */
public interface IYgmUserAddressService {

    /**
     * 查询当前用户下未逻辑删除的地址列表。
     *
     * @param userId 用户主键
     * @return 默认地址优先，其次按 id 倒序
     */
    List<YgmUserAddress> listMine(Long userId);

    /**
     * 按主键查询单条地址并校验归属。
     *
     * @param userId 用户主键
     * @param id     地址主键
     * @return 实体
     */
    YgmUserAddress getMine(Long userId, Long id);

    /**
     * 新增地址并绑定用户。
     *
     * @param userId 用户主键
     * @param entity  待落库实体
     * @return 是否插入成功
     */
    boolean saveMine(Long userId, YgmUserAddress entity);

    /**
     * 更新地址（先校验归属）。
     *
     * @param userId 用户主键
     * @param entity  含主键的实体
     * @return 是否更新成功
     */
    boolean updateMine(Long userId, YgmUserAddress entity);

    /**
     * 逻辑删除：写入 {@code deleted_at}。
     *
     * @param userId 用户主键
     * @param id     地址主键
     * @return 是否更新成功
     */
    boolean removeMine(Long userId, Long id);
}

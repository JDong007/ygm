package com.ygm.user.service;

import com.ygm.user.domain.YgmCatProfile;

import java.util.List;
import java.util.Map;

/**
 * 猫咪档案（{@code ygm_cat_profile}）业务接口，数据范围限定为「当前登录用户」。
 */
public interface IYgmCatProfileService {

    /**
     * 查询当前用户下未逻辑删除的全部猫咪档案。
     *
     * @param userId 用户主键，须与登录态一致
     * @return 档案列表，按 id 倒序
     */
    List<YgmCatProfile> listMine(Long userId);

    /**
     * 按主键查询单条档案，且校验归属当前用户。
     *
     * @param userId 用户主键
     * @param id     档案主键
     * @return 实体
     */
    YgmCatProfile getMine(Long userId, Long id);

    /**
     * 新增档案并绑定用户；若未传 {@code catNo} 则由实现类生成。
     *
     * @param userId 用户主键
     * @param entity  待落库实体
     * @return 是否插入成功
     */
    boolean saveMine(Long userId, YgmCatProfile entity);

    /**
     * 更新档案（先校验归属）。
     *
     * @param userId 用户主键
     * @param entity  含主键的实体
     * @return 是否更新成功
     */
    boolean updateMine(Long userId, YgmCatProfile entity);

    /**
     * 逻辑删除：写入 {@code deleted_at}。
     *
     * @param userId 用户主键
     * @param id     档案主键
     * @return 是否更新成功
     */
    boolean removeMine(Long userId, Long id);

    /**
     * 供下单侧组装 {@code ygm_order.cat_info} 的轻量字段快照（Map 可再序列化为 JSON）。
     *
     * @param userId 用户主键
     * @return 每猫一条 Map，键为驼峰别名
     */
    List<Map<String, Object>> listCatInfoSnapshots(Long userId);
}

package com.ygm.mjs.api;

import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;

import java.util.List;

/**
 * 喵洁士域 Dubbo 对外能力（供订单域等调用）。
 */
public interface RemoteMjsService {

    /**
     * 计算可选喵洁士候选池（可选按城市过滤）。
     *
     * @param city 城市；为空表示不过滤
     */
    List<CleanerBriefVo> listAvailableCleaners(String city);

    /**
     * 判断该喵洁士 profile 当前是否处于「可接单」等业务允许状态（具体规则由实现决定）。
     *
     * @param cleanerProfileId {@code ygm_cleaner_profile.id}
     */
    boolean isCleanerAcceptingOrders(Long cleanerProfileId);

    /**
     * 由喵洁士 profile 主键反查登录用户主键，用于身份校验与评价占位。
     */
    Long selectCleanerUserIdByProfileId(Long cleanerProfileId);

    /**
     * 按 profile 主键查询猫洁士详情（昵称、头像等来自用户表关联），供订单详情等展示。
     *
     * @param cleanerProfileId {@code ygm_cleaner_profile.id}
     * @return 不存在或已删除时 {@code null}
     */
    CleanerDetailVo getCleanerProfileForOrder(Long cleanerProfileId);
}


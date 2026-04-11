package com.ygm.mjs.service;

import com.ygm.mjs.domain.YgmCleanerProfile;

/**
 * 当前登录用户的喵洁士资料：仅处理「已通过审核」场景下的读与部分字段更新。
 */
public interface YgmCleanerProfileService {

    /**
     * 查询当前用户名下已通过审核的喵洁士资料；不存在或未通过时抛业务异常。
     *
     * @param userId 登录用户主键
     */
    YgmCleanerProfile getVerifiedProfile(Long userId);

    /**
     * 按非空字段合并更新可编辑资料（简介、接单状态等），不可改审核态。
     *
     * @param userId 登录用户主键
     * @param patch  部分字段
     * @return 是否更新到行
     */
    boolean updateMine(Long userId, YgmCleanerProfile patch);
}

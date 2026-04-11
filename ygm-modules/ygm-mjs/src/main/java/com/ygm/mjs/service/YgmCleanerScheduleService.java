package com.ygm.mjs.service;

import com.ygm.mjs.domain.YgmCleanerSchedule;

import java.util.List;

/**
 * 喵洁士周排班：作用域限定为「当前用户对应已通过审核的 profile」。
 */
public interface YgmCleanerScheduleService {

    /**
     * 按周几排序列出本人排班。
     */
    List<YgmCleanerSchedule> listMine(Long userId);

    /**
     * 新增排班；{@code cleanerId} 由服务层写入，忽略客户端篡改。
     */
    boolean saveMine(Long userId, YgmCleanerSchedule row);

    /**
     * 更新排班；校验排班归属当前喵洁士。
     */
    boolean updateMine(Long userId, YgmCleanerSchedule row);

    /**
     * 删除排班；校验归属。
     */
    boolean removeMine(Long userId, Long scheduleId);
}

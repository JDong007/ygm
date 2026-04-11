package com.ygm.mjs.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.mjs.domain.YgmCleanerSchedule;
import com.ygm.mjs.mapper.YgmCleanerScheduleMapper;
import com.ygm.mjs.service.YgmCleanerProfileService;
import com.ygm.mjs.service.YgmCleanerScheduleService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 排班 CRUD；所有写操作先解析 {@code cleanerId}，防止横向越权。
 */
@Service
@RequiredArgsConstructor
public class YgmCleanerScheduleServiceImpl implements YgmCleanerScheduleService {

    private final YgmCleanerProfileService cleanerProfileService;
    private final YgmCleanerScheduleMapper scheduleMapper;

    /**
     * 将登录用户映射为喵洁士 profile 主键；未通过审核会抛异常。
     */
    private Long cleanerId(Long userId) {
        return cleanerProfileService.getVerifiedProfile(userId).getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<YgmCleanerSchedule> listMine(Long userId) {
        Long cid = cleanerId(userId);
        return scheduleMapper.selectList(Wrappers.<YgmCleanerSchedule>lambdaQuery()
            .eq(YgmCleanerSchedule::getCleanerId, cid)
            .orderByAsc(YgmCleanerSchedule::getWeekDay));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean saveMine(Long userId, YgmCleanerSchedule row) {
        row.setCleanerId(cleanerId(userId));
        return scheduleMapper.insert(row) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateMine(Long userId, YgmCleanerSchedule row) {
        YgmCleanerSchedule db = scheduleMapper.selectById(row.getId());
        if (db == null || !db.getCleanerId().equals(cleanerId(userId))) {
            throw new ServiceException("排班不存在");
        }
        // 禁止把排班改挂到别的喵洁士名下
        row.setCleanerId(db.getCleanerId());
        return scheduleMapper.updateById(row) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeMine(Long userId, Long scheduleId) {
        YgmCleanerSchedule db = scheduleMapper.selectById(scheduleId);
        if (db == null || !db.getCleanerId().equals(cleanerId(userId))) {
            throw new ServiceException("排班不存在");
        }
        return scheduleMapper.deleteById(scheduleId) > 0;
    }
}

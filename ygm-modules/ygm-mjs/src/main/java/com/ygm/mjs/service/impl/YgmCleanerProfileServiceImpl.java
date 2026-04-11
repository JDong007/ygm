package com.ygm.mjs.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.mjs.domain.YgmCleanerProfile;
import com.ygm.mjs.mapper.YgmCleanerProfileMapper;
import com.ygm.mjs.service.YgmCleanerProfileService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

/**
 * {@link com.ygm.mjs.service.YgmCleanerProfileService} 实现。
 */
@Service
@RequiredArgsConstructor
public class YgmCleanerProfileServiceImpl implements YgmCleanerProfileService {

    private final YgmCleanerProfileMapper cleanerProfileMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public YgmCleanerProfile getVerifiedProfile(Long userId) {
        YgmCleanerProfile row = cleanerProfileMapper.selectOne(Wrappers.<YgmCleanerProfile>lambdaQuery()
            .eq(YgmCleanerProfile::getUserId, userId)
            .isNull(YgmCleanerProfile::getDeletedAt)
            .last("limit 1"));
        if (row == null) {
            throw new ServiceException("尚未创建喵洁士资料");
        }
        // apply_status=2：已通过审核（与库注释/运营配置一致）
        if (row.getApplyStatus() == null || row.getApplyStatus() != 2) {
            throw new ServiceException("喵洁士未通过审核");
        }
        return row;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateMine(Long userId, YgmCleanerProfile patch) {
        YgmCleanerProfile existing = getVerifiedProfile(userId);
        if (patch.getIntro() != null) {
            existing.setIntro(patch.getIntro());
        }
        if (patch.getCatTypes() != null) {
            existing.setCatTypes(patch.getCatTypes());
        }
        if (patch.getServiceYears() != null) {
            existing.setServiceYears(patch.getServiceYears());
        }
        if (patch.getHasFirstAid() != null) {
            existing.setHasFirstAid(patch.getHasFirstAid());
        }
        if (patch.getStatus() != null) {
            existing.setStatus(patch.getStatus());
        }
        return cleanerProfileMapper.updateById(existing) > 0;
    }
}

package com.ygm.mjs.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.mjs.domain.CleanerProfile;
import com.ygm.mjs.mapper.CleanerProfileMapper;
import com.ygm.mjs.service.CleanerProfileService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

/**
 * {@link CleanerProfileService} 实现。
 */
@Service
@RequiredArgsConstructor
public class CleanerProfileServiceImpl implements CleanerProfileService {

    private final CleanerProfileMapper cleanerProfileMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public CleanerProfile getVerifiedProfile(Long userId) {
        CleanerProfile row = cleanerProfileMapper.selectOne(Wrappers.<CleanerProfile>lambdaQuery()
            .eq(CleanerProfile::getUserId, userId)
            .isNull(CleanerProfile::getDeletedAt)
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
    public boolean updateMine(Long userId, CleanerProfile patch) {
        CleanerProfile existing = getVerifiedProfile(userId);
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

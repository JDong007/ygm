package com.ygm.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.user.domain.YgmCatProfile;
import com.ygm.user.mapper.YgmCatProfileMapper;
import com.ygm.user.service.IYgmCatProfileService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 猫咪档案业务实现：租户内按 {@code user_id} 隔离，删除采用 {@code deleted_at} 软删。
 */
@Service
@RequiredArgsConstructor
public class YgmCatProfileServiceImpl implements IYgmCatProfileService {

    private final YgmCatProfileMapper catProfileMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<YgmCatProfile> listMine(Long userId) {
        return catProfileMapper.selectList(Wrappers.<YgmCatProfile>lambdaQuery()
            .eq(YgmCatProfile::getUserId, userId)
            .isNull(YgmCatProfile::getDeletedAt)
            .orderByDesc(YgmCatProfile::getId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public YgmCatProfile getMine(Long userId, Long id) {
        YgmCatProfile row = catProfileMapper.selectById(id);
        // 防越权：必须本人且未删除
        if (row == null || row.getDeletedAt() != null || !userId.equals(row.getUserId())) {
            throw new ServiceException("猫咪档案不存在");
        }
        return row;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean saveMine(Long userId, YgmCatProfile entity) {
        entity.setUserId(userId);
        entity.setDeletedAt(null);
        // 表 cat_no 非空且无业务号时生成占位编号，避免插入失败
        if (entity.getCatNo() == null || entity.getCatNo().isBlank()) {
            entity.setCatNo("C" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()));
        }
        return catProfileMapper.insert(entity) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateMine(Long userId, YgmCatProfile entity) {
        getMine(userId, entity.getId());
        entity.setUserId(userId);
        return catProfileMapper.updateById(entity) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeMine(Long userId, Long id) {
        getMine(userId, id);
        YgmCatProfile patch = new YgmCatProfile();
        patch.setId(id);
        patch.setDeletedAt(LocalDateTime.now());
        return catProfileMapper.updateById(patch) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Map<String, Object>> listCatInfoSnapshots(Long userId) {
        return catProfileMapper.listCatInfoSnapshots(userId);
    }
}

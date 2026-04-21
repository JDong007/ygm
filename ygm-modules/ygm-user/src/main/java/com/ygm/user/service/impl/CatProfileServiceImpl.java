package com.ygm.user.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.user.domain.CatProfile;
import com.ygm.user.domain.vo.CatProfileVo;
import com.ygm.user.mapper.CatProfileMapper;
import com.ygm.user.service.ICatProfileService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 猫咪档案业务实现：租户内按 {@code user_id} 隔离，删除采用 {@code deleted_at} 软删。
 */
@Service
@RequiredArgsConstructor
public class CatProfileServiceImpl implements ICatProfileService {

    private final CatProfileMapper catProfileMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CatProfile> listMine(Long userId) {
        return catProfileMapper.selectList(Wrappers.<CatProfile>lambdaQuery()
            .eq(CatProfile::getUserId, userId)
            .isNull(CatProfile::getDeletedAt)
            .orderByDesc(CatProfile::getId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CatProfile getMine(Long userId, Long id) {
        CatProfile row = catProfileMapper.selectById(id);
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
    public boolean saveMine(Long userId, CatProfile entity) {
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
    public boolean updateMine(Long userId, CatProfile entity) {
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
        CatProfile patch = new CatProfile();
        patch.setId(id);
        patch.setDeletedAt(DateUtil.date());
        return catProfileMapper.updateById(patch) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CatProfileVo> listCatInfoSnapshots(Long userId) {
        return catProfileMapper.listCatInfoSnapshots(userId);
    }
}

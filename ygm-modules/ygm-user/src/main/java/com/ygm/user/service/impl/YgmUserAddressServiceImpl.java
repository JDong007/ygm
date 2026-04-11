package com.ygm.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.user.domain.YgmUserAddress;
import com.ygm.user.mapper.YgmUserAddressMapper;
import com.ygm.user.service.IYgmUserAddressService;
import com.ygm.user.utils.YgmCryptoUtils;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户地址业务实现：按 {@code user_id} 隔离，软删字段 {@code deleted_at}。
 */
@Service
@RequiredArgsConstructor
public class YgmUserAddressServiceImpl implements IYgmUserAddressService {

    private final YgmUserAddressMapper userAddressMapper;

    @Value("${ygm.sensitive.aes-key:}")
    private String sensitiveAesKey;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<YgmUserAddress> listMine(Long userId) {
        List<YgmUserAddress> rows = userAddressMapper.selectList(Wrappers.<YgmUserAddress>lambdaQuery()
            .eq(YgmUserAddress::getUserId, userId)
            .isNull(YgmUserAddress::getDeletedAt)
            // 默认地址优先，便于前端展示与下单默认项
            .orderByDesc(YgmUserAddress::getIsDefault)
            .orderByDesc(YgmUserAddress::getId));
        rows.forEach(this::decryptDoorPwdInPlace);
        return rows;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public YgmUserAddress getMine(Long userId, Long id) {
        YgmUserAddress row = userAddressMapper.selectById(id);
        if (row == null || row.getDeletedAt() != null || !userId.equals(row.getUserId())) {
            throw new ServiceException("地址不存在");
        }
        decryptDoorPwdInPlace(row);
        return row;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean saveMine(Long userId, YgmUserAddress entity) {
        entity.setUserId(userId);
        entity.setDeletedAt(null);
        encryptDoorPwdInPlace(entity);
        return userAddressMapper.insert(entity) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateMine(Long userId, YgmUserAddress entity) {
        getMine(userId, entity.getId());
        entity.setUserId(userId);
        encryptDoorPwdInPlace(entity);
        return userAddressMapper.updateById(entity) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeMine(Long userId, Long id) {
        getMine(userId, id);
        YgmUserAddress patch = new YgmUserAddress();
        patch.setId(id);
        patch.setDeletedAt(LocalDateTime.now());
        return userAddressMapper.updateById(patch) > 0;
    }

    private void encryptDoorPwdInPlace(YgmUserAddress entity) {
        if (entity.getDoorPwd() != null) {
            entity.setDoorPwd(YgmCryptoUtils.encryptSensitive(entity.getDoorPwd(), sensitiveAesKey));
        }
    }

    private void decryptDoorPwdInPlace(YgmUserAddress row) {
        if (row.getDoorPwd() != null) {
            row.setDoorPwd(YgmCryptoUtils.decryptSensitive(row.getDoorPwd(), sensitiveAesKey));
        }
    }
}

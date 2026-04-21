package com.ygm.user.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.user.domain.UserAddress;
import com.ygm.user.mapper.UserAddressMapper;
import com.ygm.user.service.IUserAddressService;
import com.ygm.user.utils.CryptoUtils;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户地址业务实现：按 {@code user_id} 隔离，软删字段 {@code deleted_at}。
 */
@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl implements IUserAddressService {

    private final UserAddressMapper userAddressMapper;

    @Value("${ygm.sensitive.aes-key:}")
    private String sensitiveAesKey;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserAddress> listMine(Long userId) {
        List<UserAddress> rows = userAddressMapper.selectList(Wrappers.<UserAddress>lambdaQuery()
            .eq(UserAddress::getUserId, userId)
            .isNull(UserAddress::getDeletedAt)
            // 默认地址优先，便于前端展示与下单默认项
            .orderByDesc(UserAddress::getIsDefault)
            .orderByDesc(UserAddress::getId));
        rows.forEach(this::decryptDoorPwdInPlace);
        return rows;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserAddress getMine(Long userId, Long id) {
        UserAddress row = userAddressMapper.selectById(id);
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
    public boolean saveMine(Long userId, UserAddress entity) {
        entity.setUserId(userId);
        entity.setDeletedAt(null);
        encryptDoorPwdInPlace(entity);
        return userAddressMapper.insert(entity) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateMine(Long userId, UserAddress entity) {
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
        UserAddress patch = new UserAddress();
        patch.setId(id);
        patch.setDeletedAt(DateUtil.date());
        return userAddressMapper.updateById(patch) > 0;
    }

    private void encryptDoorPwdInPlace(UserAddress entity) {
        if (entity.getDoorPwd() != null) {
            entity.setDoorPwd(CryptoUtils.encryptSensitive(entity.getDoorPwd(), sensitiveAesKey));
        }
    }

    private void decryptDoorPwdInPlace(UserAddress row) {
        if (row.getDoorPwd() != null) {
            row.setDoorPwd(CryptoUtils.decryptSensitive(row.getDoorPwd(), sensitiveAesKey));
        }
    }
}

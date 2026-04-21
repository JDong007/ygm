package com.ygm.mall.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.mall.domain.MallCart;
import com.ygm.mall.domain.MallProduct;
import com.ygm.mall.domain.MallSku;
import com.ygm.mall.domain.dto.MallCartAddRequest;
import com.ygm.mall.domain.vo.MallCartLineVo;
import com.ygm.mall.mapper.MallCartMapper;
import com.ygm.mall.mapper.MallProductMapper;
import com.ygm.mall.mapper.MallSkuMapper;
import com.ygm.mall.service.IMallCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MallCartServiceImpl implements IMallCartService {

    private final MallCartMapper mallCartMapper;
    private final MallSkuMapper mallSkuMapper;
    private final MallProductMapper mallProductMapper;

    @Override
    public List<MallCartLineVo> listCart(Long userId) {
        List<MallCart> rows = mallCartMapper.selectList(Wrappers.<MallCart>lambdaQuery()
            .eq(MallCart::getUserId, userId)
            .orderByDesc(MallCart::getUpdatedAt));
        List<MallCartLineVo> out = new ArrayList<>();
        for (MallCart row : rows) {
            MallSku sku = mallSkuMapper.selectById(row.getSkuId());
            if (sku == null) {
                continue;
            }
            MallProduct p = mallProductMapper.selectById(sku.getProductId());
            if (p == null || p.getDeletedAt() != null) {
                continue;
            }
            MallCartLineVo vo = new MallCartLineVo();
            vo.setCartId(row.getId());
            vo.setSkuId(sku.getId());
            vo.setProductId(p.getId());
            vo.setProductName(p.getProductName());
            vo.setSkuName(sku.getSkuName());
            vo.setMainImage(p.getMainImage());
            vo.setUnitPrice(sku.getSalePrice());
            vo.setQuantity(row.getQuantity());
            vo.setIsSelected(row.getIsSelected());
            out.add(vo);
        }
        return out;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(Long userId, MallCartAddRequest body) {
        MallSku sku = mallSkuMapper.selectById(body.getSkuId());
        if (sku == null) {
            throw new ServiceException("SKU 不存在");
        }
        MallProduct p = mallProductMapper.selectById(sku.getProductId());
        if (p == null || p.getDeletedAt() != null || p.getStatus() == null || p.getStatus() != 1) {
            throw new ServiceException("商品不可售");
        }
        if (body.getQuantity() > sku.getStock()) {
            throw new ServiceException("库存不足");
        }
        MallCart exist = mallCartMapper.selectOne(Wrappers.<MallCart>lambdaQuery()
            .eq(MallCart::getUserId, userId)
            .eq(MallCart::getSkuId, body.getSkuId()));
        Date now = new Date();
        if (exist == null) {
            MallCart c = new MallCart();
            c.setUserId(userId);
            c.setSkuId(body.getSkuId());
            c.setQuantity(body.getQuantity());
            c.setIsSelected(1);
            c.setCreatedAt(now);
            c.setUpdatedAt(now);
            mallCartMapper.insert(c);
        } else {
            int next = exist.getQuantity() + body.getQuantity();
            if (next > sku.getStock()) {
                throw new ServiceException("库存不足");
            }
            exist.setQuantity(next);
            exist.setUpdatedAt(now);
            mallCartMapper.updateById(exist);
        }
    }

    @Override
    public void removeLine(Long userId, Long skuId) {
        mallCartMapper.delete(Wrappers.<MallCart>lambdaQuery()
            .eq(MallCart::getUserId, userId)
            .eq(MallCart::getSkuId, skuId));
    }
}

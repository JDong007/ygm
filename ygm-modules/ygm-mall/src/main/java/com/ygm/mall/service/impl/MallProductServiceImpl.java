package com.ygm.mall.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.mall.domain.MallProduct;
import com.ygm.mall.domain.MallSku;
import com.ygm.mall.domain.vo.MallProductBriefVo;
import com.ygm.mall.domain.vo.MallProductDetailVo;
import com.ygm.mall.domain.vo.MallSkuVo;
import com.ygm.mall.mapper.MallProductMapper;
import com.ygm.mall.mapper.MallSkuMapper;
import com.ygm.mall.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MallProductServiceImpl implements IMallProductService {

    private final MallProductMapper mallProductMapper;
    private final MallSkuMapper mallSkuMapper;

    @Override
    public List<MallProductBriefVo> listOnShelf() {
        List<MallProduct> list = mallProductMapper.selectList(Wrappers.<MallProduct>lambdaQuery()
            .eq(MallProduct::getStatus, 1)
            .isNull(MallProduct::getDeletedAt)
            .orderByDesc(MallProduct::getIsHot)
            .orderByDesc(MallProduct::getId)
            .last("LIMIT 200"));
        return list.stream().map(p -> {
            MallProductBriefVo vo = MapstructUtils.convert(p, MallProductBriefVo.class);
            vo.setProductName(p.getProductName());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public MallProductDetailVo detail(Long productId) {
        MallProduct p = mallProductMapper.selectById(productId);
        if (p == null || p.getDeletedAt() != null || p.getStatus() == null || p.getStatus() != 1) {
            throw new ServiceException("商品不存在或已下架");
        }
        MallProductDetailVo vo = MapstructUtils.convert(p, MallProductDetailVo.class);
        vo.setProductName(p.getProductName());
        List<MallSku> skus = mallSkuMapper.selectList(Wrappers.<MallSku>lambdaQuery()
            .eq(MallSku::getProductId, productId)
            .orderByAsc(MallSku::getId));
        vo.setSkus(skus.stream().map(s -> MapstructUtils.convert(s, MallSkuVo.class)).collect(Collectors.toList()));
        return vo;
    }
}

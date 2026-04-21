package com.ygm.mall.service;

import com.ygm.mall.domain.vo.MallProductBriefVo;
import com.ygm.mall.domain.vo.MallProductDetailVo;

import java.util.List;

public interface IMallProductService {

    List<MallProductBriefVo> listOnShelf();

    MallProductDetailVo detail(Long productId);
}

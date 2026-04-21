package com.ygm.mall.service;

import com.ygm.mall.domain.dto.MallCartAddRequest;
import com.ygm.mall.domain.vo.MallCartLineVo;

import java.util.List;

public interface IMallCartService {

    List<MallCartLineVo> listCart(Long userId);

    void addOrUpdate(Long userId, MallCartAddRequest body);

    void removeLine(Long userId, Long skuId);
}

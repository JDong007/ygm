package com.ygm.mall.dubbo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.mall.api.RemoteMallGroupBuyJobService;
import com.ygm.mall.domain.MallProduct;
import com.ygm.mall.mapper.MallProductMapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@DubboService
@RequiredArgsConstructor
public class RemoteMallGroupBuyJobServiceImpl implements RemoteMallGroupBuyJobService {

    private final MallProductMapper mallProductMapper;

    @Override
    public int expireEndedGroupBuys() {
        Date now = new Date();
        return mallProductMapper.update(null, Wrappers.<MallProduct>lambdaUpdate()
            .set(MallProduct::getStatus, 0)
            .set(MallProduct::getUpdatedAt, now)
            .eq(MallProduct::getIsGroupBuy, 1)
            .eq(MallProduct::getStatus, 1)
            .isNotNull(MallProduct::getGroupBuyEndAt)
            .lt(MallProduct::getGroupBuyEndAt, now));
    }
}

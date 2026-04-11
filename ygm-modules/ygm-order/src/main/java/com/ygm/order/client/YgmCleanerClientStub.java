package com.ygm.order.client;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * RPC 未就绪时的占位实现
 */
@Primary
@Component
public class YgmCleanerClientStub implements YgmCleanerClient {

    /**
     * {@inheritDoc}
     * <p>占位逻辑：仅校验主键非空且为正，不访问喵洁士库。</p>
     */
    @Override
    public boolean isCleanerAcceptingOrders(Long cleanerProfileId) {
        // 联调前避免订单模块强依赖 mjs 数据源
        return cleanerProfileId != null && cleanerProfileId > 0;
    }
}

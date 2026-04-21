package com.ygm.mjs.dubbo;

import com.ygm.mjs.api.RemoteMjsService;
import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import com.ygm.mjs.mapper.CleanerQueryMapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 喵洁士域 Dubbo 服务实现。
 */
@Service
@DubboService
@RequiredArgsConstructor
public class RemoteMjsServiceImpl implements RemoteMjsService {

    private final CleanerQueryMapper cleanerQueryMapper;

    @Override
    public List<CleanerBriefVo> listAvailableCleaners(String city) {
        return cleanerQueryMapper.selectAvailableCleaners(city);
    }

    @Override
    public boolean isCleanerAcceptingOrders(Long cleanerProfileId) {
        if (cleanerProfileId == null || cleanerProfileId <= 0) {
            return false;
        }
        Integer ok = cleanerQueryMapper.isCleanerAcceptingOrders(cleanerProfileId);
        return ok != null && ok == 1;
    }

    @Override
    public Long selectCleanerUserIdByProfileId(Long cleanerProfileId) {
        return cleanerQueryMapper.selectCleanerUserIdByProfileId(cleanerProfileId);
    }

    @Override
    public CleanerDetailVo getCleanerProfileForOrder(Long cleanerProfileId) {
        if (cleanerProfileId == null || cleanerProfileId <= 0) {
            return null;
        }
        return cleanerQueryMapper.selectCleanerDetail(cleanerProfileId);
    }
}


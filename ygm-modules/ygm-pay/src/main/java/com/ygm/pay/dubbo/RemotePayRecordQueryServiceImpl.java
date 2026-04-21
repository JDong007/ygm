package com.ygm.pay.dubbo;

import com.ygm.pay.api.RemotePayRecordQueryService;
import com.ygm.pay.api.dto.PayRecordBriefDto;
import com.ygm.pay.domain.PayRecord;
import com.ygm.pay.mapper.PayRecordMapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * {@link RemotePayRecordQueryService} 实现。
 */
@Service
@DubboService
@RequiredArgsConstructor
public class RemotePayRecordQueryServiceImpl implements RemotePayRecordQueryService {

    private final PayRecordMapper payRecordMapper;

    @Override
    public List<PayRecordBriefDto> listByOrderNo(String orderNo) {
        List<PayRecord> list = payRecordMapper.selectByOrderNo(orderNo);
        return list.stream().map(this::toBrief).toList();
    }

    private PayRecordBriefDto toBrief(PayRecord pr) {
        PayRecordBriefDto d = new PayRecordBriefDto();
        d.setOrderNo(pr.getOrderNo());
        d.setPayChannel(pr.getPayChannel());
        d.setAmount(pr.getAmount());
        d.setStatus(pr.getStatus());
        d.setThirdTradeNo(pr.getThirdTradeNo());
        d.setUpdatedAt(pr.getUpdatedAt());
        return d;
    }
}

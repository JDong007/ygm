package com.ygm.ai.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.ai.constants.AiVideoProcessStatus;
import com.ygm.ai.domain.OrderVideo;
import com.ygm.ai.mapper.OrderVideoMapper;
import com.ygm.ai.service.IAiOrderVideoInsightService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiOrderVideoInsightServiceImpl implements IAiOrderVideoInsightService {

    private final OrderVideoMapper orderVideoMapper;
    private final AiOrderVideoProcessRunner processRunner;

    @Override
    public void processPendingVideos() {
        List<OrderVideo> batch = orderVideoMapper.selectList(Wrappers.<OrderVideo>lambdaQuery()
            .eq(OrderVideo::getAiProcessed, AiVideoProcessStatus.PENDING)
            .orderByAsc(OrderVideo::getId)
            .last("LIMIT 10"));
        for (OrderVideo v : batch) {
            try {
                processRunner.processPendingRow(v);
            } catch (Exception e) {
                log.error("order_video ai process failed id={} orderId={}", v.getId(), v.getOrderId(), e);
                markVideoFailed(v.getId());
                processRunner.syncReportForOrder(v.getOrderId());
            }
        }
    }

    private void markVideoFailed(Long videoId) {
        orderVideoMapper.update(null, Wrappers.<OrderVideo>lambdaUpdate()
            .set(OrderVideo::getAiProcessed, AiVideoProcessStatus.FAILED)
            .eq(OrderVideo::getId, videoId));
    }
}

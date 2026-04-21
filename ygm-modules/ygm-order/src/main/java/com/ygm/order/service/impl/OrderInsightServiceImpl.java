package com.ygm.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.order.domain.AiReport;
import com.ygm.order.domain.Order;
import com.ygm.order.domain.OrderVideo;
import com.ygm.order.domain.enums.ServiceInsightStatus;
import com.ygm.order.domain.vo.AiReportInsightVo;
import com.ygm.order.domain.vo.ServiceInsightMessages;
import com.ygm.order.domain.vo.ServiceInsightVo;
import com.ygm.order.mapper.AiReportMapper;
import com.ygm.order.mapper.OrderMapper;
import com.ygm.order.mapper.OrderVideoMapper;
import com.ygm.order.service.IOrderInsightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrderInsightServiceImpl implements IOrderInsightService {

    private static final int VS_PENDING = 0;
    private static final int VS_PROCESSING = 1;
    private static final int VS_DONE = 2;
    private static final int VS_FAILED = 3;

    private final OrderMapper orderMapper;
    private final OrderVideoMapper orderVideoMapper;
    private final AiReportMapper aiReportMapper;

    @Override
    public ServiceInsightVo getServiceInsight(Long userId, Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("仅下单用户可查看喵星云摘要");
        }
        List<OrderVideo> videos = orderVideoMapper.selectList(Wrappers.<OrderVideo>lambdaQuery()
            .eq(OrderVideo::getOrderId, orderId)
            .orderByAsc(OrderVideo::getId));
        ServiceInsightVo vo = new ServiceInsightVo();
        if (videos.isEmpty()) {
            vo.setStatus(ServiceInsightStatus.NO_VIDEO);
            vo.setMessage(ServiceInsightMessages.NO_VIDEO);
            return vo;
        }
        boolean anyFailed = videos.stream().anyMatch(v -> Objects.equals(v.getAiProcessed(), VS_FAILED));
        boolean anyPending = videos.stream().anyMatch(v -> {
            Integer s = v.getAiProcessed();
            return s == null || s == VS_PENDING || s == VS_PROCESSING;
        });
        AiReport report = aiReportMapper.selectOne(Wrappers.<AiReport>lambdaQuery().eq(AiReport::getOrderId, orderId));
        if (anyFailed) {
            vo.setStatus(ServiceInsightStatus.FAILED);
            vo.setMessage(ServiceInsightMessages.FAILED);
            if (report != null) {
                vo.setReport(toReportVo(report));
            }
            return vo;
        }
        if (anyPending) {
            vo.setStatus(ServiceInsightStatus.PROCESSING);
            vo.setMessage(ServiceInsightMessages.PROCESSING);
            return vo;
        }
        if (report == null) {
            vo.setStatus(ServiceInsightStatus.PROCESSING);
            vo.setMessage(ServiceInsightMessages.PROCESSING);
            return vo;
        }
        vo.setStatus(ServiceInsightStatus.READY);
        vo.setMessage(ServiceInsightMessages.READY);
        vo.setReport(toReportVo(report));
        return vo;
    }

    private static AiReportInsightVo toReportVo(AiReport r) {
        AiReportInsightVo v = new AiReportInsightVo();
        v.setGenerateTime(r.getGenerateTime());
        v.setHighlightMomentsJson(r.getHighlightMoments());
        v.setAbnormalAlertsJson(r.getAbnormalAlerts());
        v.setFeedingTimes(r.getFeedingTimes());
        v.setWaterTimes(r.getWaterTimes());
        v.setLitterTimes(r.getLitterTimes());
        v.setPlayDuration(r.getPlayDuration());
        v.setCatMood(r.getCatMood());
        return v;
    }
}

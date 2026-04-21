package com.ygm.ai.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.ai.constants.AiVideoProcessStatus;
import com.ygm.ai.domain.AiReport;
import com.ygm.ai.domain.OrderVideo;
import com.ygm.ai.mapper.AiReportMapper;
import com.ygm.ai.mapper.OrderVideoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 单条录像行的事务边界（避免同类自调用导致事务不生效）。
 */
@Service
@RequiredArgsConstructor
public class AiOrderVideoProcessRunner {

    private final OrderVideoMapper orderVideoMapper;
    private final AiReportMapper aiReportMapper;

    @Transactional(rollbackFor = Exception.class)
    public void processPendingRow(OrderVideo v) {
        int u = orderVideoMapper.update(null, Wrappers.<OrderVideo>lambdaUpdate()
            .set(OrderVideo::getAiProcessed, AiVideoProcessStatus.PROCESSING)
            .eq(OrderVideo::getId, v.getId())
            .eq(OrderVideo::getAiProcessed, AiVideoProcessStatus.PENDING));
        if (u == 0) {
            return;
        }
        int sec = v.getDuration() != null ? v.getDuration() : 0;
        if (sec < 0) {
            throw new IllegalArgumentException("invalid duration");
        }
        orderVideoMapper.update(null, Wrappers.<OrderVideo>lambdaUpdate()
            .set(OrderVideo::getAiProcessed, AiVideoProcessStatus.DONE)
            .eq(OrderVideo::getId, v.getId()));
        recomputeReportIfOrderStable(v.getOrderId());
    }

    /**
     * 外部将某行标记失败后，尝试汇总订单报告（若该订单下录像均已终态）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncReportForOrder(Long orderId) {
        recomputeReportIfOrderStable(orderId);
    }

    private void recomputeReportIfOrderStable(Long orderId) {
        List<OrderVideo> all = orderVideoMapper.selectList(Wrappers.<OrderVideo>lambdaQuery()
            .eq(OrderVideo::getOrderId, orderId));
        if (all.isEmpty()) {
            return;
        }
        boolean pending = all.stream().anyMatch(x -> {
            Integer s = x.getAiProcessed();
            return s == null || s == AiVideoProcessStatus.PENDING || s == AiVideoProcessStatus.PROCESSING;
        });
        if (pending) {
            return;
        }
        boolean anyFailed = all.stream().anyMatch(x -> Objects.equals(x.getAiProcessed(), AiVideoProcessStatus.FAILED));
        int totalSec = all.stream()
            .filter(x -> Objects.equals(x.getAiProcessed(), AiVideoProcessStatus.DONE))
            .mapToInt(x -> x.getDuration() != null ? x.getDuration() : 0)
            .sum();

        String highlights = JSONUtil.toJsonStr(List.of(
            JSONUtil.createObj()
                .set("title", "服务录像总览")
                .set("totalDurationSec", totalSec)
                .set("videoCount", all.size())
        ));
        String alerts;
        if (anyFailed) {
            List<Long> bad = all.stream()
                .filter(x -> Objects.equals(x.getAiProcessed(), AiVideoProcessStatus.FAILED))
                .map(OrderVideo::getId)
                .collect(Collectors.toList());
            alerts = JSONUtil.toJsonStr(List.of(
                JSONUtil.createObj()
                    .set("type", "VIDEO_PROCESS_FAILED")
                    .set("videoIds", bad)
            ));
        } else {
            alerts = "[]";
        }

        int feeding = Math.min(5, Math.max(0, totalSec / 3600));
        int water = Math.min(3, Math.max(0, totalSec / 7200));
        int litter = Math.min(3, Math.max(0, totalSec / 10800));
        int playMin = Math.min(180, Math.max(0, totalSec / 60));

        Date now = new Date();
        AiReport existing = aiReportMapper.selectOne(Wrappers.<AiReport>lambdaQuery()
            .eq(AiReport::getOrderId, orderId));
        if (existing == null) {
            AiReport r = new AiReport();
            r.setOrderId(orderId);
            r.setGenerateTime(now);
            r.setHighlightMoments(highlights);
            r.setAbnormalAlerts(alerts);
            r.setFeedingTimes(feeding);
            r.setWaterTimes(water);
            r.setLitterTimes(litter);
            r.setPlayDuration(playMin);
            r.setCatMood(anyFailed ? "anxious" : "normal");
            r.setCreatedAt(now);
            aiReportMapper.insert(r);
        } else {
            existing.setGenerateTime(now);
            existing.setHighlightMoments(highlights);
            existing.setAbnormalAlerts(alerts);
            existing.setFeedingTimes(feeding);
            existing.setWaterTimes(water);
            existing.setLitterTimes(litter);
            existing.setPlayDuration(playMin);
            existing.setCatMood(anyFailed ? "anxious" : "normal");
            aiReportMapper.updateById(existing);
        }
    }
}

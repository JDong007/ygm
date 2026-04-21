package com.ygm.ai.job;

import com.ygm.ai.service.IAiOrderVideoInsightService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时消费 {@code ygm_order_video.ai_processed=0}；生产可改为 SnailJob / MQ。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderVideoAiProcessJob {

    private final IAiOrderVideoInsightService aiOrderVideoInsightService;

    @Scheduled(fixedDelayString = "${ygm.ai.order-video-process-delay-ms:30000}")
    public void tick() {
        try {
            aiOrderVideoInsightService.processPendingVideos();
        } catch (Exception e) {
            log.warn("OrderVideoAiProcessJob tick failed", e);
        }
    }
}

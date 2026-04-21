package com.ygm.ai.service;

/**
 * 喵星云：消费 {@code ygm_order_video} 待处理行并写入/更新 {@code ygm_ai_report}。
 */
public interface IAiOrderVideoInsightService {

    /**
     * 拉取一批 {@code ai_processed=0} 的录像并处理（幂等、单条失败不影响同批其他条）。
     */
    void processPendingVideos();
}

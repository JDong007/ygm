package com.ygm.ai.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 排行榜刷新占位：当前 SQL 无独立榜单表，本类预留。
 * 接入 SnailJob 时可在 {@code ygm-job} 注册同名 {@code @JobExecutor} 或在此模块引入 snailjob 客户端后挂载任务。
 */
@Slf4j
@Component
public class YgmRankingRefreshJob {

    /**
     * 无操作占位，便于后续替换为聚合 {@code ygm_ai_score} 的定时任务。
     */
    public void refreshRankingStub() {
        log.debug("YgmRankingRefreshJob: stub no-op");
    }
}

package com.ygm.ai.service.impl;

import com.ygm.ai.domain.AiScore;
import com.ygm.ai.mapper.AiScoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 将「评分落库」与「报告 URL 更新」拆成短事务，避免 Wanx 异步轮询长时间占用连接。
 */
@Service
@RequiredArgsConstructor
public class CatScoreTransactionalHelper {

    private final AiScoreMapper aiScoreMapper;

    @Transactional(rollbackFor = Exception.class)
    public void insertScoreRow(AiScore row) {
        aiScoreMapper.insert(row);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateReportCardUrl(Long id, String reportCardUrl) {
        AiScore patch = new AiScore();
        patch.setId(id);
        patch.setReportCardUrl(reportCardUrl);
        aiScoreMapper.updateById(patch);
    }
}

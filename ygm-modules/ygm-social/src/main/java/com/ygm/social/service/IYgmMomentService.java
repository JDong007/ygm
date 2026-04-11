package com.ygm.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.social.domain.YgmMoment;

/**
 * 动态发布与时间线查询。
 */
public interface IYgmMomentService {

    /**
     * 发布动态；默认审核通过以便时间线可见（无人工审核后台时）。
     */
    Long publish(Long userId, YgmMoment body);

    /**
     * 分页时间线：已审核且未删除，按创建时间倒序。
     */
    Page<YgmMoment> feed(long pageNum, long pageSize);

    /**
     * 单条详情（同样仅展示已通过且未删）。
     */
    YgmMoment getVisible(Long id);
}

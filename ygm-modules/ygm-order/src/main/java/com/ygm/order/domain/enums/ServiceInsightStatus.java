package com.ygm.order.domain.enums;

/**
 * 喵星云 {@code GET /order/{id}/service-insight} 聚合态（与录像行 {@code ai_processed} 组合推导）。
 */
public enum ServiceInsightStatus {

    /** 报告已生成且可展示 */
    READY,
    /** 无录像 */
    NO_VIDEO,
    /** 仍有录像待分析或分析中 */
    PROCESSING,
    /** 存在分析失败的录像片段 */
    FAILED
}

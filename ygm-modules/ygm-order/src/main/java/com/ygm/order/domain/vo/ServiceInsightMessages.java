package com.ygm.order.domain.vo;

import com.ygm.order.domain.enums.ServiceInsightStatus;

/**
 * 与 {@link ServiceInsightStatus} 配套的用户可读文案（T046）。
 */
public final class ServiceInsightMessages {

    private ServiceInsightMessages() {
    }

    public static final String NO_VIDEO = "本订单暂无服务录像，无法生成喵星云摘要。";
    public static final String PROCESSING = "录像分析进行中，请稍后再查看喵星云摘要。";
    public static final String FAILED = "部分录像分析未成功，摘要可能不完整；你可稍后重试或联系客服。";
    public static final String READY = "喵星云摘要已就绪。";

    public static String forStatus(ServiceInsightStatus s) {
        return switch (s) {
            case NO_VIDEO -> NO_VIDEO;
            case PROCESSING -> PROCESSING;
            case FAILED -> FAILED;
            case READY -> READY;
        };
    }
}

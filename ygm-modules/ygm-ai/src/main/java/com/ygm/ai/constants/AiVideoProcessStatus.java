package com.ygm.ai.constants;

/**
 * {@code ygm_order_video.ai_processed}
 */
public final class AiVideoProcessStatus {

    private AiVideoProcessStatus() {
    }

    public static final int PENDING = 0;
    public static final int PROCESSING = 1;
    public static final int DONE = 2;
    /** 处理失败（扩展值，库注释可为 0/1/2，运行态写入 3） */
    public static final int FAILED = 3;
}

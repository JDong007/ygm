package com.ygm.ai.constants;

/**
 * {@code ygm_sys_config.config_key} 中与 AI 助手相关的键；种子可在运营后台或 SQL 中补充。
 */
public final class AiBizConfigKeys {

    private AiBizConfigKeys() {
    }

    /**
     * 猫咪助手每日用户消息条数上限（仅统计 role=用户侧发言，整数）。
     */
    public static final String AI_ASSISTANT_DAILY_CAP = "ai_assistant_daily_cap";
}

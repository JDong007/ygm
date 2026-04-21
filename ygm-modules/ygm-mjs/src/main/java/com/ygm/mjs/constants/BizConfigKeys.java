package com.ygm.mjs.constants;

import com.ygm.mjs.controller.CleanerLevelController;

/**
 * {@code ygm_sys_config.config_key} 与 DDL 种子对齐；代码中仅读取已接入的键，其余供运营或其它服务扩展。
 */
public final class BizConfigKeys {

    private BizConfigKeys() {
    }

    /** 已接入：{@link CleanerLevelController} */
    public static final String MJS_LEVEL_THRESHOLDS = "mjs_level_thresholds";

    /** 种子中存在，应用侧尚未读取 */
    public static final String MJS_DEPOSIT_AMOUNT = "mjs_deposit_amount";
    public static final String ORDER_COMMISSION_RATE = "order_commission_rate";
    public static final String ORDER_AUTO_CONFIRM_HOURS = "order_auto_confirm_hours";
    public static final String VIDEO_EXPIRE_DAYS = "video_expire_days";
    public static final String AI_SCORE_FREE_DAILY = "ai_score_free_daily";
    public static final String LOST_CAT_NOTIFY_RADIUS = "lost_cat_notify_radius";
    public static final String CHARITY_FOOD_PER_ORDER = "charity_food_per_order";
    public static final String PLATFORM_NAME = "platform_name";
    public static final String CUSTOMER_SERVICE_PHONE = "customer_service_phone";
}

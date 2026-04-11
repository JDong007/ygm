package com.ygm.order.constants;

/**
 * 客户端 API 权限字（与 {@code @SaCheckPermission} 搭配；不在本仓维护 sys_menu/sys_role 种子）
 */
public final class AppApiPermissions {

    /** 禁止实例化 */
    private AppApiPermissions() {
    }

    /** 下单 */
    public static final String CAT_ORDER_CREATE = "cat:order:create";
    /** 查看订单 */
    public static final String CAT_ORDER_VIEW = "cat:order:view";
    /** 喵洁士接单 */
    public static final String CAT_ORDER_ACCEPT = "cat:order:accept";
    /** 用户确认完成 */
    public static final String CAT_ORDER_COMPLETE = "cat:order:complete";
}

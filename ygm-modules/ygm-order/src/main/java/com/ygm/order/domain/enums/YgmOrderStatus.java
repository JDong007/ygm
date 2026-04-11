package com.ygm.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * {@code ygm_order.status}：0待分配 1待服务 2服务中 3待确认 4已完成 5已取消
 */
@Getter
@AllArgsConstructor
public enum YgmOrderStatus {

    PENDING_ASSIGN(0, "待分配"),
    PENDING_SERVICE(1, "待服务"),
    IN_SERVICE(2, "服务中"),
    PENDING_CONFIRM(3, "待确认"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消");

    private final int code;
    private final String label;

    /**
     * 按库表整型状态码解析枚举；未知码返回 {@code null}。
     *
     * @param code {@code ygm_order.status}
     */
    public static YgmOrderStatus of(int code) {
        for (YgmOrderStatus v : values()) {
            if (v.code == code) {
                return v;
            }
        }
        return null;
    }
}

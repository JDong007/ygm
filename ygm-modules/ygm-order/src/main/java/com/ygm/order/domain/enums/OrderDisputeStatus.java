package com.ygm.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * {@code ygm_order_dispute.status}
 */
@Getter
@AllArgsConstructor
public enum OrderDisputeStatus {

    SUBMITTED(0, "已提交"),
    IN_PROGRESS(1, "处理中"),
    AWAIT_OTHER(2, "待对方"),
    RESOLVED(3, "已解决"),
    REJECTED(4, "已驳回"),
    WITHDRAWN(5, "已撤销");

    private final int code;
    private final String label;

    public static boolean isTerminal(int code) {
        return code == RESOLVED.code || code == REJECTED.code || code == WITHDRAWN.code;
    }

    public static OrderDisputeStatus of(int code) {
        for (OrderDisputeStatus v : values()) {
            if (v.code == code) {
                return v;
            }
        }
        return null;
    }
}

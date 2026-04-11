package com.ygm.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * {@code ygm_order.order_type}：1铲屎 2喂猫 3陪玩 4综合托管 5医疗陪护
 */
@Getter
@AllArgsConstructor
public enum YgmOrderType {

    LITTER(1, "铲屎"),
    FEED(2, "喂猫"),
    PLAY(3, "陪玩"),
    BOARDING(4, "综合托管"),
    MEDICAL(5, "医疗陪护");

    private final int code;
    private final String label;

    /**
     * 按 {@code ygm_order.order_type} 解析；未知返回 {@code null}。
     */
    public static YgmOrderType of(int code) {
        for (YgmOrderType v : values()) {
            if (v.code == code) {
                return v;
            }
        }
        return null;
    }
}

package com.ygm.order.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * 订单 {@code address_info} JSON：解析冗余的地址表主键等。
 */
public final class OrderAddressInfoParser {

    private OrderAddressInfoParser() {
    }

    /**
     * 从地址快照 JSON 中读取 {@code id}（对应 {@code ygm_user_address.id}），便于兼容与索引。
     */
    public static Long parseAddressId(String addressInfo) {
        if (StrUtil.isBlank(addressInfo)) {
            return null;
        }
        try {
            JSONObject o = JSONUtil.parseObj(addressInfo.trim());
            Long id = o.getLong("id");
            return id != null && id > 0 ? id : null;
        } catch (Exception ignored) {
            return null;
        }
    }
}

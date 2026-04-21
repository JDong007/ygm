package com.ygm.order.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 从订单 {@code cat_info} 字段解析猫咪档案 ID（快照 JSON 对象或数组）。
 */
public final class OrderCatInfoParser {

    private OrderCatInfoParser() {
    }

    /**
     * 解析出档案主键列表，保持 JSON 中出现顺序并去重。
     */
    public static List<Long> parseCatProfileIds(String catInfo) {
        if (StrUtil.isBlank(catInfo)) {
            return List.of();
        }
        String raw = catInfo.trim();
        try {
            if (raw.startsWith("[")) {
                return idsFromArray(JSONUtil.parseArray(raw));
            }
            JSONObject obj = JSONUtil.parseObj(raw);
            Long id = obj.getLong("id");
            return id != null && id > 0 ? List.of(id) : List.of();
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private static List<Long> idsFromArray(JSONArray arr) {
        if (arr == null || arr.isEmpty()) {
            return List.of();
        }
        Set<Long> seen = new LinkedHashSet<>();
        List<Long> out = new ArrayList<>();
        for (int i = 0; i < arr.size(); i++) {
            Object el = arr.get(i);
            if (!(el instanceof JSONObject jo)) {
                continue;
            }
            Long id = jo.getLong("id");
            if (id != null && id > 0 && seen.add(id)) {
                out.add(id);
            }
        }
        return out;
    }
}

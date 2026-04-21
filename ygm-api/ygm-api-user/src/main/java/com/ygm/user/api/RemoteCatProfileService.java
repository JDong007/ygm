package com.ygm.user.api;

import com.ygm.user.api.domain.vo.RemoteCatProfileVo;

import java.util.List;

/**
 * 猫咪档案 Dubbo 能力（供订单等模块按档案 ID 拉取展示数据）。
 */
public interface RemoteCatProfileService {

    /**
     * 按猫咪主键列表查询档案列表
     * 返回顺序与 {@code catProfileIds} 中首次出现的顺序一致；非法或越权 ID 被跳过。
     *
     * @param catProfileIds    档案主键列表（通常来自订单 {@code cat_info} JSON 内的 id）
     */
    List<RemoteCatProfileVo> listCatProfilesByIds(List<Long> catProfileIds);
}

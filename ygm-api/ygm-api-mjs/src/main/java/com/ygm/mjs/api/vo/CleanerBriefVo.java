package com.ygm.mjs.api.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单「可选喵洁士」列表中的简要展示字段（跨服务复用）。
 */
@Data
public class CleanerBriefVo implements Serializable {

    private Long id;
    private String mjsNo;
    private BigDecimal rating;
    private Integer level;

    /** 展示用昵称（来自用户域） */
    private String nickname;
    /** 展示用头像（可能为 URL 或资源 OSS 主键字符串） */
    private String avatar;
}


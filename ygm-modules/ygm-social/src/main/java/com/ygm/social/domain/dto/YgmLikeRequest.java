package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 点赞请求：目标类型 + 目标主键。
 */
@Data
public class YgmLikeRequest {

    /**
     * {@code ygm_like.target_type}
     */
    @NotNull
    private Integer targetType;
    @NotNull
    private Long targetId;
}

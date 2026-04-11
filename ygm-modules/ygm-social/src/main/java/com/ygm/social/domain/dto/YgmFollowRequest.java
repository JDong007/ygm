package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 关注请求。
 */
@Data
public class YgmFollowRequest {

    /**
     * {@code ygm_follow.follow_type}：1用户 2猫咪
     */
    @NotNull
    private Integer followType;
    @NotNull
    private Long targetId;
}

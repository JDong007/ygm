package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收藏 / 取消收藏动态。
 */
@Data
public class MomentCollectRequest {

    @NotNull(message = "momentId不能为空")
    private Long momentId;
}

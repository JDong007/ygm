package com.ygm.order.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 喵洁士接单请求：携带要绑定的 profile 主键。
 */
@Data
public class YgmOrderAcceptRequest {

    /** {@code ygm_cleaner_profile.id}，须与当前登录用户一致 */
    @NotNull
    private Long cleanerProfileId;
}

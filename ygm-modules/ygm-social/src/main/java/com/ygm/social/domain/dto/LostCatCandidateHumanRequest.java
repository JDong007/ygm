package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发布者标记候选：1疑似 2排除
 */
@Data
public class LostCatCandidateHumanRequest {

    @NotNull
    private Integer humanStatus;
}

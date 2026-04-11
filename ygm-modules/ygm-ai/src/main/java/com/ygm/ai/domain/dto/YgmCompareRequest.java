package com.ygm.ai.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class YgmCompareRequest {

    @NotNull
    private Long scoreIdLeft;
    @NotNull
    private Long scoreIdRight;
}

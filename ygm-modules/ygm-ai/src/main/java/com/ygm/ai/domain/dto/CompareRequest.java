package com.ygm.ai.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CompareRequest {

    @NotNull
    private Long scoreIdLeft;
    @NotNull
    private Long scoreIdRight;
}

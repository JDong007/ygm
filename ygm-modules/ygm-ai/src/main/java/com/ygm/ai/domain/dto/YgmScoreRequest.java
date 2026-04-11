package com.ygm.ai.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class YgmScoreRequest {

    @NotBlank
    private String photoUrl;
    private Long catId;
}

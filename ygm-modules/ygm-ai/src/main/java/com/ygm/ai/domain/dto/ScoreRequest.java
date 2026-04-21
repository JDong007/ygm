package com.ygm.ai.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ScoreRequest {

    @NotBlank
    private String photoUrl;
    private Long catId;
}

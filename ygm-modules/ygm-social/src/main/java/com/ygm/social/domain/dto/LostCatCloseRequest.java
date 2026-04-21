package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 关闭启示：1已找回 2已放弃
 */
@Data
public class LostCatCloseRequest {

    @NotNull
    private Integer status;
}

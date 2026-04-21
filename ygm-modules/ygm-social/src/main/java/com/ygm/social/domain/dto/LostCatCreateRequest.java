package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 发布寻猫启示
 */
@Data
public class LostCatCreateRequest {

    @NotBlank
    @Size(max = 128)
    private String title;

    private String description;
    /** 图片 URL 或 ossId 列表 */
    private List<String> photos;

    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal rewardAmount;
}

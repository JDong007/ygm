package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 提交线索
 */
@Data
public class LostCatClueCreateRequest {

    @NotBlank
    @Size(max = 512)
    private String content;

    private List<String> photos;
}

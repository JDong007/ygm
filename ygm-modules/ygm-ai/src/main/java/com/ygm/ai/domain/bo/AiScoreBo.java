package com.ygm.ai.domain.bo;

import com.ygm.ai.domain.AiScore;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.util.Date;

/**
 * AI 猫咪评分记录 {@code ygm_ai_score} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = AiScore.class, reverseConvertGenerate = false)
public class AiScoreBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    private Long catId;

    @NotBlank(message = "photoUrl不能为空", groups = {AddGroup.class, EditGroup.class})
    private String photoUrl;

    private Integer appearanceScore;
    private Integer cutenessScore;
    private Integer healthScore;
    private Integer activityScore;
    private Integer overallScore;
    private String breedRankHint;
    private String reportCardUrl;
    private String compareResult;
    private Date createdAt;
}


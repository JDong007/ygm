package com.ygm.ai.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.ai.domain.AiScore;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * AI 猫咪评分记录 {@code ygm_ai_score} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AiScore.class)
public class AiScoreVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("ID")
    private Long id;

    private Long userId;
    private Long catId;

    @ExcelProperty("图片URL")
    private String photoUrl;

    private Integer appearanceScore;
    private Integer cutenessScore;
    private Integer healthScore;
    private Integer activityScore;

    @ExcelProperty("综合分")
    private Integer overallScore;

    private String breedRankHint;
    private String reportCardUrl;
    private String compareResult;
    private Date createdAt;
}


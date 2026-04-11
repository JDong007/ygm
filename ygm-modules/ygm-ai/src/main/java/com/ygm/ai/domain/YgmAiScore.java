package com.ygm.ai.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI 猫咪评分记录 {@code ygm_ai_score}
 */
@Data
@TableName("ygm_ai_score")
public class YgmAiScore implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long catId;
    private String photoUrl;
    private Integer appearanceScore;
    private Integer cutenessScore;
    private Integer healthScore;
    private Integer activityScore;
    private Integer overallScore;
    private String breedRankHint;
    private String reportCardUrl;
    /** 双猫对比文案，对比接口写入 */
    private String compareResult;
    private LocalDateTime createdAt;
}

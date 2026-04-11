package com.ygm.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 双向评价 {@code ygm_evaluation}；{@code evaluator_type} 区分铲屎官评喵洁士 / 反向。
 */
@Data
@TableName("ygm_evaluation")
public class YgmEvaluation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long evaluatorId;
    private Long evaluateeId;
    /** 1：用户评喵洁士；2：喵洁士评用户 */
    private Integer evaluatorType;
    private BigDecimal overallRating;
    private String content;
    private String tags;
    private String photos;
    private Integer isAnonymous;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}

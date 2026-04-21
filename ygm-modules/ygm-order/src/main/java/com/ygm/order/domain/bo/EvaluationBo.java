package com.ygm.order.domain.bo;

import com.ygm.order.domain.Evaluation;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 双向评价 {@code ygm_evaluation} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Evaluation.class, reverseConvertGenerate = false)
public class EvaluationBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "orderId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long orderId;

    @NotNull(message = "evaluatorId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long evaluatorId;

    @NotNull(message = "evaluateeId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long evaluateeId;

    private Integer evaluatorType;
    private BigDecimal overallRating;
    private String content;
    private String tags;
    private String photos;
    private Integer isAnonymous;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}


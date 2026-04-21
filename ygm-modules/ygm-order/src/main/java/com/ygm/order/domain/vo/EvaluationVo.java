package com.ygm.order.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.order.domain.Evaluation;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 双向评价 {@code ygm_evaluation} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Evaluation.class)
public class EvaluationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("评价ID")
    private Long id;

    private Long orderId;
    private Long evaluatorId;
    private Long evaluateeId;
    private Integer evaluatorType;

    @ExcelProperty("总体评分")
    private BigDecimal overallRating;

    private String content;
    private String tags;
    private String photos;
    private Integer isAnonymous;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}


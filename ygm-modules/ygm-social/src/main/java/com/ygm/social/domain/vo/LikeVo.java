package com.ygm.social.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.social.domain.Like;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 点赞 {@code ygm_like} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Like.class)
public class LikeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("点赞ID")
    private Long id;

    private Long userId;
    private Integer targetType;
    private Long targetId;
    private Date createdAt;
}


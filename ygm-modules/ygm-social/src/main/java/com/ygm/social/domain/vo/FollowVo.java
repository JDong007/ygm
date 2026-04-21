package com.ygm.social.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.social.domain.Follow;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 关注 {@code ygm_follow} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Follow.class)
public class FollowVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("关注ID")
    private Long id;

    private Long userId;
    private Integer followType;
    private Long targetId;
    private Date createdAt;
}


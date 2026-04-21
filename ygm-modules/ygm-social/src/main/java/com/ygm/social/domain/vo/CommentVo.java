package com.ygm.social.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.social.domain.Comment;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 动态评论 {@code ygm_comment} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Comment.class)
public class CommentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("评论ID")
    private Long id;

    private Long momentId;
    private Long userId;
    private Long parentId;
    private Long replyToUserId;

    @ExcelProperty("内容")
    private String content;

    private Date createdAt;
}


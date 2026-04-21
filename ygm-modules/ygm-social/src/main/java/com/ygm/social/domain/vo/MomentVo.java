package com.ygm.social.domain.vo;

import cn.idev.excel.annotation.ExcelIgnore;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.social.domain.Moment;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 喵友圈动态 {@code ygm_moment} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Moment.class)
public class MomentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("动态ID")
    private Long id;

    private Long userId;

    @ExcelProperty("内容")
    private String content;

    private Integer contentType;
    private String mediaUrls;
    /** 资源服务 ossId 列表（JSON 数组字符串） */
    private String mediaOssIds;
    /** 视频列表封面 ossId */
    private String coverOssId;
    private Long topicId;
    private Long catId;
    private String location;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer likeCount;
    private Integer commentCount;
    private Integer collectCount;
    private Integer viewCount;
    private Integer contentLevel;
    private Integer auditStatus;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;

    /** 当前登录用户是否已点赞（未登录为 false） */
    @ExcelIgnore
    private Boolean likedMe;
    /** 当前登录用户是否已收藏（未登录为 false） */
    @ExcelIgnore
    private Boolean collectedMe;
}


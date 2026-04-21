package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 喵友圈动态 {@code ygm_moment}；{@code media_urls} 存 JSON 数组字符串。
 */
@Data
@TableName("ygm_moment")
public class Moment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    /** 1图文 2视频 */
    private Integer contentType;
    private String mediaUrls;
    /** 资源服务 ossId 列表（JSON 数组字符串） */
    private String mediaOssIds;
    /** 视频动态列表封面：首帧图等资源 ossId */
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
    /** 0待审核 1通过 2拒绝 */
    private Integer auditStatus;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}

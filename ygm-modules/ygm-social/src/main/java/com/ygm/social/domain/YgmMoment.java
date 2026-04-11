package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 喵友圈动态 {@code ygm_moment}；{@code media_urls} 存 JSON 数组字符串。
 */
@Data
@TableName("ygm_moment")
public class YgmMoment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    /** 1图文 2视频 */
    private Integer contentType;
    private String mediaUrls;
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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}

package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 动态评论 {@code ygm_comment}；{@code parent_id} 为空表示根评论。
 */
@Data
@TableName("ygm_comment")
public class YgmComment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long momentId;
    private Long userId;
    private Long parentId;
    private Long replyToUserId;
    private String content;
    private LocalDateTime createdAt;
}

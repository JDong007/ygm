package com.ygm.social.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发表评论请求（不包含 userId，由服务端从登录态写入）。
 */
@Data
public class CommentPublishBo {

    @NotNull(message = "momentId不能为空")
    private Long momentId;

    @NotBlank(message = "content不能为空")
    @Size(max = 500, message = "评论最多500字")
    private String content;

    private Long parentId;
    private Long replyToUserId;
}

package com.ygm.social.domain.bo;

import com.ygm.social.domain.Comment;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.util.Date;

/**
 * 动态评论 {@code ygm_comment} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Comment.class, reverseConvertGenerate = false)
public class CommentBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "momentId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long momentId;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    private Long parentId;
    private Long replyToUserId;

    @NotBlank(message = "content不能为空", groups = {AddGroup.class, EditGroup.class})
    private String content;

    private Date createdAt;
}


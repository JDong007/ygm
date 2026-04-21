package com.ygm.social.domain.bo;

import com.ygm.social.domain.Like;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.util.Date;

/**
 * 点赞 {@code ygm_like} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Like.class, reverseConvertGenerate = false)
public class LikeBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    @NotNull(message = "targetType不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer targetType;

    @NotNull(message = "targetId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long targetId;

    private Date createdAt;
}


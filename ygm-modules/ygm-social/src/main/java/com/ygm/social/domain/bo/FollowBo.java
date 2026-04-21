package com.ygm.social.domain.bo;

import com.ygm.social.domain.Follow;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.util.Date;

/**
 * 关注 {@code ygm_follow} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Follow.class, reverseConvertGenerate = false)
public class FollowBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    @NotNull(message = "followType不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer followType;

    @NotNull(message = "targetId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long targetId;

    private Date createdAt;
}


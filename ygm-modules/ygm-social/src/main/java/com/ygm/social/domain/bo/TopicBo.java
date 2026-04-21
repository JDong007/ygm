package com.ygm.social.domain.bo;

import com.ygm.social.domain.Topic;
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
 * 话题 {@code ygm_topic} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Topic.class, reverseConvertGenerate = false)
public class TopicBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotBlank(message = "topicName不能为空", groups = {AddGroup.class, EditGroup.class})
    private String topicName;

    private String topicIcon;
    private String description;
    private Integer isHot;
    private Integer postCount;
    private Date createdAt;
    private Date updatedAt;
}


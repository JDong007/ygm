package com.ygm.social.domain.bo;

import com.ygm.social.domain.Moment;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 喵友圈动态 {@code ygm_moment} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Moment.class, reverseConvertGenerate = false)
public class MomentBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "userId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    @NotBlank(message = "content不能为空", groups = {AddGroup.class, EditGroup.class})
    private String content;

    private Integer contentType;
    private String mediaUrls;
    /** 资源服务 ossId 列表（JSON 数组字符串） */
    private String mediaOssIds;
    /** 视频封面 ossId（与 {@code mediaOssIds} 中视频条目独立） */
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
}


package com.ygm.order.domain.bo;

import com.ygm.order.domain.OrderVideo;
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
 * 服务录像元数据 {@code ygm_order_video} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = OrderVideo.class, reverseConvertGenerate = false)
public class OrderVideoBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "orderId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long orderId;

    @NotBlank(message = "videoUrl不能为空", groups = {AddGroup.class, EditGroup.class})
    private String videoUrl;

    private Date startTime;
    private Date endTime;
    private Integer duration;
    private Long fileSize;
    private Date expireAt;
    private Integer aiProcessed;
    private Date createdAt;
}


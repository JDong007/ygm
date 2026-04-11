package com.ygm.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 服务录像元数据 {@code ygm_order_video}（对象存储 URL 等）。
 */
@Data
@TableName("ygm_order_video")
public class YgmOrderVideo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    /** OSS / CDN 等可访问地址 */
    private String videoUrl;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration;
    private Long fileSize;
    private LocalDateTime expireAt;
    private Integer aiProcessed;
    private LocalDateTime createdAt;
}

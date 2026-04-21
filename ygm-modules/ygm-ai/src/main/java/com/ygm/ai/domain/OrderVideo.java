package com.ygm.ai.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 与订单库 {@code ygm_order_video} 对齐（AI 侧异步处理写回 {@code ai_processed}）。
 */
@Data
@TableName("ygm_order_video")
public class OrderVideo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String videoUrl;
    private Date startTime;
    private Date endTime;
    private Integer duration;
    private Long fileSize;
    private Date expireAt;
    private Integer aiProcessed;
    private Date createdAt;
}

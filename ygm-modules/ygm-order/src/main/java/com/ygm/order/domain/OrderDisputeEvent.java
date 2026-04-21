package com.ygm.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * {@code ygm_order_dispute_event}
 */
@Data
@TableName("ygm_order_dispute_event")
public class OrderDisputeEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long disputeId;
    /** 1用户 2系统 3运营 */
    private Integer actorType;
    private Long actorUserId;
    /** 1补充说明 2阶段变更 3退款状态更新 */
    private Integer eventType;
    private String content;
    private Date createdAt;
}

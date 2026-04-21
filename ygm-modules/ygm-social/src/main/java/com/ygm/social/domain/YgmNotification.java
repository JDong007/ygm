package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * {@code ygm_notification}
 */
@Data
@TableName("ygm_notification")
public class YgmNotification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 1系统 2订单 3社交 4活动 5公益 */
    private Integer type;
    private String title;
    private String body;
    private String sourceType;
    private Long sourceId;
    private String extra;
    private Integer isRead;
    private Date createdAt;
}

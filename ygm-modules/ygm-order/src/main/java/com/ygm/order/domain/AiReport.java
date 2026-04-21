package com.ygm.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 喵星云报告只读映射 {@code ygm_ai_report}。
 */
@Data
@TableName("ygm_ai_report")
public class AiReport implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Date generateTime;
    private String highlightMoments;
    private String abnormalAlerts;
    private Integer feedingTimes;
    private Integer waterTimes;
    private Integer litterTimes;
    private Integer playDuration;
    private String catMood;
    private Date createdAt;
}

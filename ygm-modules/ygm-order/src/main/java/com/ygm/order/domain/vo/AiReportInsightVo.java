package com.ygm.order.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class AiReportInsightVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Date generateTime;
    /** JSON 字符串（高光片段数组） */
    private String highlightMomentsJson;
    /** JSON 字符串（异常/告警数组） */
    private String abnormalAlertsJson;
    private Integer feedingTimes;
    private Integer waterTimes;
    private Integer litterTimes;
    private Integer playDuration;
    private String catMood;
}

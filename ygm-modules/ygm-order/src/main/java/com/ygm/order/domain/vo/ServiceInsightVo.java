package com.ygm.order.domain.vo;

import com.ygm.order.domain.enums.ServiceInsightStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ServiceInsightVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private ServiceInsightStatus status;
    private String message;
    /** 报告摘要：仅 {@link ServiceInsightStatus#READY} 或部分失败但仍有报告时有值 */
    private AiReportInsightVo report;
}

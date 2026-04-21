package com.ygm.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class MallOrderLogisticsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String carrier;
    private String trackingNo;
    private Integer orderStatus;
    private List<LogisticsNodeVo> nodes;
}

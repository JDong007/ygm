package com.ygm.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class LogisticsNodeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String time;
    private String description;
}

package com.ygm.social.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class LostCatVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String photosJson;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal rewardAmount;
    private Integer status;
    private Long winnerClueId;
    private Date createdAt;
}

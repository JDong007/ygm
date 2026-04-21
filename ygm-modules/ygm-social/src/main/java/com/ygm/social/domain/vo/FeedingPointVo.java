package com.ygm.social.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class FeedingPointVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String locationName;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer serviceRadius;
    private String photosJson;
    private Integer catCount;
    private Integer isNeutered;
    private Integer urgencyLevel;
    private Integer heatValue;
    private Date createdAt;
}

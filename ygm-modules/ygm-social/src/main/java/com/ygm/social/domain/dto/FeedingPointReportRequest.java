package com.ygm.social.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 上报投喂点
 */
@Data
public class FeedingPointReportRequest {

    @Size(max = 100)
    private String locationName;

    @Size(max = 200)
    private String address;

    @NotNull
    private BigDecimal longitude;

    @NotNull
    private BigDecimal latitude;

    private Integer serviceRadius;
    private List<String> photos;
    private Integer catCount;
    /** 是否已绝育提示：0否 1是 null未知 */
    private Integer isNeutered;
    /** 1一般 2较急 3紧急 */
    private Integer urgencyLevel;
}

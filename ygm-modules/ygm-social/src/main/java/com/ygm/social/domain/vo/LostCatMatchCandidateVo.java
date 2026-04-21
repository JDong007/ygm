package com.ygm.social.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class LostCatMatchCandidateVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long lostCatId;
    private Long clueId;
    private BigDecimal score;
    private Integer confidenceLabel;
    private Integer humanStatus;
    private Date createdAt;
    private Date updatedAt;
}

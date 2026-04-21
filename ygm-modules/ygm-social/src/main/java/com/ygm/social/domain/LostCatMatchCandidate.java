package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * {@code ygm_lost_cat_match_candidate}
 */
@Data
@TableName("ygm_lost_cat_match_candidate")
public class LostCatMatchCandidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long lostCatId;
    private Long clueId;
    private BigDecimal score;
    private Integer confidenceLabel;
    private Integer humanStatus;
    private Date createdAt;
    private Date updatedAt;
}

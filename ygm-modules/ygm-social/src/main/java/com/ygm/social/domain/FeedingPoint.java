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
 * {@code ygm_feeding_point}
 */
@Data
@TableName("ygm_feeding_point")
public class FeedingPoint implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String locationName;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer serviceRadius;
    private String photos;
    private Integer catCount;
    private Integer isNeutered;
    private Integer urgencyLevel;
    private Integer heatValue;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}

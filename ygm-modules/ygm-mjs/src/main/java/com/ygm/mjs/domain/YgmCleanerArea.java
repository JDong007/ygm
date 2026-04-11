package com.ygm.mjs.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 喵洁士服务区域，对应表 {@code ygm_cleaner_area}
 */
@Data
@TableName("ygm_cleaner_area")
public class YgmCleanerArea implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long cleanerId;
    private String province;
    private String city;
    private String district;
    private String street;
    private BigDecimal centerLongitude;
    private BigDecimal centerLatitude;
    private Integer serviceRadius;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
